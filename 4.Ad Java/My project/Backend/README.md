# Backend · API quản lý sinh viên

[Tổng quan và tài khoản mẫu](../README.md) · [Frontend](../Frontend/README.md)

Backend dùng Java 17, Spring Boot 4.2.0, Spring Data JPA và MySQL. Spring Security kiểm tra JWT và quyền truy cập. Dự án có sẵn Maven Wrapper nên bạn có thể chạy lệnh Maven mà không cần cài Maven riêng.

## Chạy API

Mở PowerShell trong thư mục `Backend`. Đặt `JAVA_HOME` trỏ tới thư mục JDK 17 nếu máy chưa cấu hình. Kiểm tra phiên bản bằng `.\mvnw.cmd -v`.

1. Khởi động MySQL. Dùng một database riêng cho dự án vì Hibernate chạy với `ddl-auto=update` và có thể cập nhật cấu trúc bảng.
2. Chạy các lệnh sau trong cùng cửa sổ PowerShell. Thay tên người dùng bằng tài khoản MySQL của bạn. Lệnh thứ hai yêu cầu nhập mật khẩu mà không ghi mật khẩu vào lịch sử lệnh.

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = (Get-Credential -UserName $env:DB_USERNAME -Message "MySQL").GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

3. Chờ log `Started StudentManagementSystemApplication`, sau đó mở [giao diện](../Frontend/README.md). Dừng bằng `Ctrl+C`.

Trên Linux hoặc macOS, đặt các biến môi trường tương ứng và chạy `sh mvnw spring-boot:run`. Lần chạy đầu cần Internet để tải Maven và thư viện.

### Cấu hình

Các giá trị mặc định nằm trong [application.properties](src/main/resources/application.properties). Biến môi trường PowerShell chỉ có hiệu lực trong phiên hiện tại. Nếu chạy từ IDE, đặt chúng trong cấu hình chạy của IDE.

| Biến | Mặc định | Khi nào cần đổi |
| --- | --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/student_management_system?createDatabaseIfNotExist=true` | MySQL dùng cổng hoặc database khác |
| `DB_USERNAME` | `root` | Dùng tài khoản MySQL riêng |
| `DB_PASSWORD` | Trống | MySQL yêu cầu mật khẩu |
| `SERVER_PORT` | `8082` | Cổng đang bận. Cập nhật cả URL ở frontend |
| `JWT_SECRET` | Sinh ngẫu nhiên khi khởi động | Đặt khóa bí mật ngẫu nhiên đủ dài nếu cần giữ phiên sau khi khởi động lại |
| `JWT_EXPIRATION_MS` | `86400000` | Thay thời hạn token, mặc định 24 giờ |

Nếu tài khoản MySQL không có quyền tạo database, tạo trước `student_management_system` và cấp quyền cần thiết cho tài khoản dự án. [DataSeeder](src/main/java/com/vti/student_management_system/common/config/DataSeeder.java) bỏ qua bước tạo dữ liệu nếu đã có tài khoản.

## Kiểm tra API

Mở PowerShell thứ hai khi backend đang chạy. Ví dụ này đăng nhập và đọc trang đầu tiên mà không in token ra màn hình.

```powershell
$api = "http://localhost:8082/api"
$body = @{ identifier = "admin"; password = "admin123" } | ConvertTo-Json
$login = Invoke-RestMethod "$api/auth/login" -Method Post -ContentType "application/json" -Body $body
$headers = @{ Authorization = "Bearer $($login.token)" }
$result = Invoke-RestMethod "$api/students?page=1&size=5" -Headers $headers
$result.content | Select-Object studentCode, fullName, className
```

API nhận `page=1` cho trang đầu. Trường `number` trong kết quả của Spring bắt đầu từ 0.

| Thao tác | Endpoint | Vai trò |
| --- | --- | --- |
| Đăng nhập | `POST /api/auth/login` | Công khai |
| Xem danh sách sinh viên | `GET /api/students` | Admin, giảng viên |
| Tạo sinh viên | `POST /api/students` | Admin |
| Xem hồ sơ cá nhân | `GET /api/students/me` | Sinh viên |
| Lưu bảng điểm | `POST /api/scores/batch` | Admin, giảng viên |
| Xem điểm cá nhân | `GET /api/scores/my` | Sinh viên |
| Xuất báo cáo | `GET /api/reports/export/csv` | Admin, giảng viên |
| Quản lý tài khoản | `GET /api/accounts` | Admin |

## Đọc mã nguồn và chạy test

Mở [package chính](src/main/java/com/vti/student_management_system). Thư mục `common` chứa cấu hình, bảo mật, xử lý lỗi và công thức tính điểm. Thư mục `modules` chia theo chức năng.

Để hiểu cách tìm sinh viên, đi theo luồng [StudentController](src/main/java/com/vti/student_management_system/modules/students/controller/StudentController.java) → [StudentService](src/main/java/com/vti/student_management_system/modules/students/service/StudentService.java) → [StudentRepository](src/main/java/com/vti/student_management_system/modules/students/repository/StudentRepository.java). Entity ánh xạ bảng MySQL, còn DTO mô tả dữ liệu gửi và nhận qua API.

Chạy `.\mvnw.cmd test` trong `Backend`. Bộ test dùng [H2 trong bộ nhớ](src/test/resources/application.properties) để kiểm tra tính điểm và khởi tạo Spring Context. Kết nối MySQL thực tế cần kiểm tra riêng bằng ví dụ API ở trên.

# Hệ thống quản lý sinh viên

Ứng dụng web giúp quản trị viên quản lý hồ sơ và lớp học, giảng viên nhập điểm theo học kỳ, sinh viên theo dõi kết quả học tập. Giao diện dùng HTML, CSS và JavaScript để gọi REST API của Spring Boot. Dữ liệu được lưu trong MySQL.

[Hướng dẫn Backend](Backend/README.md) · [Hướng dẫn Frontend](Frontend/README.md) · [Mô hình dữ liệu](docs/architecture.md)

## Chạy trên máy cá nhân

1. Cài JDK 17, khởi động MySQL và làm theo [các bước chạy API](Backend/README.md#chạy-api). Backend mặc định dùng cổng `8082`.
2. Mở [Frontend/index.html](Frontend/index.html) bằng Live Server trong VS Code. Nếu mở thư mục dự án làm gốc, truy cập [trang đăng nhập](http://127.0.0.1:5500/Frontend/login.html).
3. Chọn một tài khoản mẫu bên dưới. Đăng xuất trước khi chuyển vai trò trong cùng trình duyệt.

| Vai trò | Tên đăng nhập | Mật khẩu mẫu | Trang đầu tiên |
| --- | --- | --- | --- |
| Quản trị viên | `admin` | `admin123` | Quản lý sinh viên |
| Giảng viên | `teacher1` | `teacher123` | Quản lý điểm số |
| Sinh viên | `SV2024001` | `123456` | Bảng điểm và GPA |

Các tài khoản trên dành cho dữ liệu mẫu. Backend chỉ tạo dữ liệu mẫu khi bảng tài khoản trống. Quản trị viên cấp tài khoản cho người dùng mới.

## Giao diện theo vai trò

### Quản trị viên

Quản trị viên có thể thêm, sửa và xóa hồ sơ, quản lý lớp, môn học, tài khoản và quyền truy cập. Để thử phân trang với 6 sinh viên mẫu, chọn **Số dòng → 5** rồi chuyển sang trang 2.


### Giảng viên

Chọn học kỳ **2025-2026 HK1**, môn **INT101** và lớp **CNTT01-K24**. Với sinh viên `SV2024001`, điểm giữa kỳ 9 và cuối kỳ 8,8 cho kết quả **9 × 30% + 8,8 × 70% = 8,86**. Nhấn **Lưu bảng điểm** để ghi các thay đổi. Giảng viên cũng có thể xem báo cáo và xuất CSV.


### Sinh viên

Đăng nhập bằng `SV2024001` và tìm dòng **INT101** để đối chiếu điểm **8,86** và điểm chữ **A**. Sinh viên có thể lọc bảng điểm theo học kỳ, xem GPA hệ 4, tín chỉ tích lũy và cập nhật thông tin cá nhân.


## Phạm vi sử dụng

Đây là dự án học tập. Màn hình đăng nhập hiển thị tài khoản mẫu và API khôi phục mật khẩu trả OTP trực tiếp để thử nghiệm. Trước khi dùng với dữ liệu thật, cần tắt tài khoản mẫu, thay cơ chế gửi OTP và cấu hình khóa JWT riêng.

# Frontend · Giao diện quản lý sinh viên

[Tổng quan và ảnh từng vai trò](../README.md) · [Cấu hình Backend](../Backend/README.md)

Giao diện dùng HTML, CSS, JavaScript thuần và Bootstrap 5.3.3. Không cần cài npm hoặc chạy bước build. Trình duyệt cần Internet để tải Bootstrap từ CDN.

## Mở giao diện

1. [Khởi động backend](../Backend/README.md#chạy-api) và kiểm tra API trên cổng 8082.
2. Trong VS Code, mở thư mục dự án, nhấp phải vào [index.html](index.html) rồi chọn **Open with Live Server**.
3. Mở [trang chính](http://127.0.0.1:5500/Frontend/index.html). Nếu Live Server chạy từ thư mục `Frontend`, dùng [đường dẫn ngắn](http://127.0.0.1:5500/index.html). Thay cổng 5500 bằng cổng Live Server hiển thị nếu cần.
4. Đăng nhập bằng [tài khoản mẫu](../README.md#chạy-trên-máy-cá-nhân). Trang chính chuyển người dùng đến màn hình phù hợp với vai trò.

## Tìm đúng file để sửa

Mỗi màn hình có một file HTML cho bố cục và một file JavaScript cùng tên cho xử lý sự kiện, gọi API và hiển thị dữ liệu.

| Màn hình | Giao diện | Xử lý |
| --- | --- | --- |
| Đăng nhập và khôi phục mật khẩu | [login.html](login.html) | [login.js](js/login.js) |
| Sinh viên | [students.html](students.html) | [students.js](js/students.js) |
| Lớp học | [classes.html](classes.html) | [classes.js](js/classes.js) |
| Môn học | [courses.html](courses.html) | [courses.js](js/courses.js) |
| Tài khoản và phân quyền | [accounts.html](accounts.html) | [accounts.js](js/accounts.js) |
| Nhập điểm | [scores.html](scores.html) | [scores.js](js/scores.js) |
| Thống kê, CSV và in báo cáo | [reports.html](reports.html) | [reports.js](js/reports.js) |
| Cổng sinh viên | [student-portal.html](student-portal.html) | [student-portal.js](js/student-portal.js) |

### Ví dụ tìm theo tên sinh viên

1. Người dùng nhập từ khóa vào ô `searchInput` trong [students.html](students.html).
2. Hàm `loadStudents` trong [students.js](js/students.js) gửi từ khóa, lớp, trạng thái, số trang và số dòng qua [api.js](js/api.js).
3. Khi có kết quả, trang hiển thị các dòng trong `content`. Hàm `renderPagination` trong [ui.js](js/ui.js) tạo nút chuyển trang.

Để chỉnh màu hoặc bố cục, mở [style.css](style.css). Để đổi menu Admin và giảng viên, mở [layout.js](js/layout.js). Menu sinh viên nằm trong [student-portal.html](student-portal.html). [auth.js](js/auth.js) lưu phiên và chuyển trang theo vai trò. Backend vẫn kiểm tra quyền cho từng yêu cầu.

## Đổi địa chỉ API

Mặc định [api.js](js/api.js) gọi `http://localhost:8082/api`. Nếu backend chuyển sang cổng 8083, mở DevTools → Console tại trang frontend và chạy đoạn sau. Chỉ dùng địa chỉ backend bạn tin cậy vì trình duyệt gửi token theo yêu cầu.

```js
localStorage.setItem('sms_api_base', 'http://localhost:8083/api');
location.reload();
```

Để trở về mặc định, chạy `localStorage.removeItem('sms_api_base')` rồi tải lại trang.

## Kiểm tra nhanh

- **Admin** chọn 5 dòng mỗi trang, chuyển sang trang 2 rồi lọc theo lớp. Kết quả phải quay về trang 1.
- **Giảng viên** chọn học kỳ, môn và lớp để xem bảng điểm. Menu quản lý tài khoản chỉ xuất hiện với Admin.
- **Sinh viên** lọc bảng điểm theo học kỳ rồi mở thông tin cá nhân. Chỉ hồ sơ của người đăng nhập được hiển thị.

Nếu trang không tải dữ liệu, kiểm tra URL và mã phản hồi trong DevTools → Network. Với lỗi 401, đăng nhập lại. Với lỗi 403, kiểm tra quyền của tài khoản đang dùng.

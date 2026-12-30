# Quản lý sinh viên

Mở index.html bằng Live Server. Backend mặc định chạy ở http://localhost:8082/api.
Cần Internet để tải Bootstrap từ CDN.

## Cách đọc code

Mỗi màn hình có một file HTML và một file JavaScript cùng tên trong js/.
Ví dụ, mở students.html để xem bảng và biểu mẫu, rồi xem js/students.js để tìm cách tải danh sách và lưu sinh viên.

- index.html chuyển đến trang phù hợp với vai trò đã đăng nhập.
- login.html xử lý đăng nhập và quên mật khẩu.
- students.html, classes.html, courses.html và accounts.html là các trang quản lý.
- scores.html dùng để nhập điểm, reports.html để xem báo cáo.
- student-portal.html dành cho sinh viên.
- style.css định dạng chung cho tất cả các trang.
- js/api.js gửi yêu cầu tới backend.
- js/auth.js quản lý đăng nhập và phân quyền.
- js/layout.js tạo menu, tiêu đề và hộp thoại đổi mật khẩu.
- js/ui.js chứa các hàm dùng chung như phân trang và hiển thị thông báo.
## Tài khoản mẫu (tự động tạo bởi DataSeeder)

- **Admin**: `admin` / `admin123`
- **Giảng viên**: `teacher1` / `teacher123`
- **Sinh viên**: `SV2024001` / `123456`


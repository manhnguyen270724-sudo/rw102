# Kiến trúc theo tài liệu thiết kế

## Entity và quan hệ

| Entity | Trường chính theo tài liệu giao diện đầy đủ | Quan hệ |
| --- | --- | --- |
| `Account` | `account_id`, `username`, `password_hash`, `email`, `role`, `status` | 1–1 với `Student`; `username` và `email` duy nhất |
| `Class` | `class_id`, `class_name`, `department`, `academic_year` | 1–N với `Student` |
| `Student` | `student_id`, `account_id`, `class_id`, `student_code`, `full_name`, `dob`, `gender`, `phone`, `address`, `status` | N–1 với `Class`; 1–N với `Score` |
| `Course` | `course_id`, `course_code`, `course_name`, `credits` | 1–N với `Score` |
| `Score` | `score_id`, `student_id`, `course_id`, `midterm_score`, `final_score`, `total_score`, `semester` | N–1 với `Student` và `Course` |

Tất cả bảng dùng khóa chính tương ứng theo hậu tố `_id`. `Student.account_id` là khóa ngoại duy nhất để bảo đảm liên kết 1–1. Mỗi điểm thuộc về một sinh viên, một môn và một học kỳ.

## Giao diện

| Thư mục Frontend | Màn hình trong tài liệu đầy đủ |
| --- | --- |
| `pages/auth` | Đăng nhập, khôi phục mật khẩu bằng email/OTP |
| `pages/admin/students` | Danh sách, tìm kiếm, lọc lớp, phân trang, thêm/sửa/xem hồ sơ |
| `pages/admin/classes` | Danh sách lớp, khoa, niên khóa, số sinh viên |
| `pages/admin/courses` | Mã môn, tên môn, tín chỉ |
| `pages/admin/accounts` | Username, email, role, khóa/mở khóa, đặt lại mật khẩu |
| `pages/teacher/scores` | Chọn học kỳ/môn/lớp, nhập điểm, lưu bảng điểm |
| `pages/reports` | Tỷ lệ qua môn, xếp loại, thống kê theo lớp/khoa, xuất báo cáo |
| `pages/student-portal` | Hồ sơ cá nhân, GPA, tín chỉ tích lũy, bảng điểm |

## Điểm cần thống nhất khi triển khai entity

- Bản ERD/prototype ngắn không liệt kê đầy đủ `gender`, `phone`, `address`, `semester`; bản giao diện đầy đủ có các trường này và được ưu tiên ở đây.
- `total_score` được mô tả là điểm tự tính trong giao diện, nhưng cũng xuất hiện trong danh sách cột của ERD. Khi triển khai cần quyết định chỉ tính khi đọc hay lưu snapshot sau khi nhập điểm.
- Tài liệu chưa chốt công thức trọng số điểm, ngưỡng đạt, thang xếp loại GPA và kiểu lưu học kỳ. Không suy diễn các quy tắc đó từ mockup.

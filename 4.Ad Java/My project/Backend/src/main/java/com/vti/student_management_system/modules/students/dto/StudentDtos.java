package com.vti.student_management_system.modules.students.dto;

import com.vti.student_management_system.modules.students.entity.Gender;
import com.vti.student_management_system.modules.students.entity.StudentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public final class StudentDtos {

    public record StudentResponse(
            Integer studentId,
            Integer accountId,
            String username,
            String email,
            Integer classId,
            String className,
            String department,
            String academicYear,
            String studentCode,
            String fullName,
            LocalDate dob,
            Gender gender,
            String phone,
            String address,
            StudentStatus status
    ) {}

    public record StudentRequest(
            @NotBlank(message = "Mã sinh viên không được để trống") String studentCode,
            @NotBlank(message = "Họ và tên không được để trống") String fullName,
            @NotNull(message = "Ngày sinh không được để trống") LocalDate dob,
            @NotNull(message = "Giới tính không được để trống") Gender gender,
            @NotNull(message = "Lớp hành chính không được để trống") Integer classId,
            @NotNull(message = "Trạng thái học tập không được để trống") StudentStatus status,
            @NotBlank(message = "Email tài khoản không được để trống")
            @Email(message = "Email không hợp lệ") String email,
            String phone,
            String address,
            String password
    ) {}

    public record UpdateMyProfileRequest(
            LocalDate dob,
            Gender gender,
            String phone,
            String address
    ) {}
}

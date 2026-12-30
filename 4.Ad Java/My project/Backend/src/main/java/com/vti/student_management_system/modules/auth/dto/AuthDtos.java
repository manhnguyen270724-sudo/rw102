package com.vti.student_management_system.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    public record LoginRequest(
            @NotBlank(message = "Vui lòng nhập tên đăng nhập hoặc email") String identifier,
            @NotBlank(message = "Vui lòng nhập mật khẩu") String password
    ) {}

    public record LoginResponse(
            String token,
            Integer accountId,
            String username,
            String email,
            String role,
            String fullName,
            Integer studentId
    ) {}

    public record ForgotPasswordRequest(
            @NotBlank(message = "Vui lòng nhập email")
            @Email(message = "Email không hợp lệ") String email
    ) {}

    public record ResetPasswordRequest(
            @NotBlank(message = "Vui lòng nhập email")
            @Email(message = "Email không hợp lệ") String email,
            @NotBlank(message = "Vui lòng nhập mã OTP") String otpCode,
            @NotBlank(message = "Vui lòng nhập mật khẩu mới")
            @Size(min = 6, message = "Mật khẩu mới phải có ít nhất 6 ký tự") String newPassword
    ) {}

    public record ChangePasswordRequest(
            @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại") String currentPassword,
            @NotBlank(message = "Vui lòng nhập mật khẩu mới")
            @Size(min = 6, message = "Mật khẩu mới phải có ít nhất 6 ký tự") String newPassword
    ) {}
}

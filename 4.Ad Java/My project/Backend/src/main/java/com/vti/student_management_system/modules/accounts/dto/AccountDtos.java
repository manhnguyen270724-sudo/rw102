package com.vti.student_management_system.modules.accounts.dto;

import com.vti.student_management_system.modules.accounts.entity.AccountStatus;
import com.vti.student_management_system.modules.accounts.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AccountDtos {

    public record AccountResponse(
            Integer accountId,
            String username,
            String email,
            Role role,
            AccountStatus status
    ) {}

    public record CreateAccountRequest(
            @NotBlank(message = "Tên đăng nhập không được để trống") String username,
            @NotBlank(message = "Email không được để trống")
            @Email(message = "Email không hợp lệ") String email,
            @NotBlank(message = "Mật khẩu không được để trống")
            @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự") String password,
            @NotNull(message = "Vai trò không được để trống") Role role
    ) {}

    public record UpdateRoleRequest(
            @NotNull(message = "Vai trò không được để trống") Role role
    ) {}

    public record UpdateStatusRequest(
            @NotNull(message = "Trạng thái không được để trống") AccountStatus status
    ) {}

    public record AdminResetPasswordRequest(
            @NotBlank(message = "Mật khẩu mới không được để trống")
            @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự") String newPassword
    ) {}
}

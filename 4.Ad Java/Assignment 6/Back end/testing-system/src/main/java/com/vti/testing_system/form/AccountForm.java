package com.vti.testing_system.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Shared input form fields and validation rules for Account create/update requests.
 */
@Getter
@Setter
public abstract class AccountForm {

    @NotBlank(message = "Email không được để trống!")
    @Email(message = "Email không đúng định dạng!")
    @Size(max = 100, message = "Email tối đa 100 ký tự!")
    private String email;

    @NotBlank(message = "User name không được để trống!")
    @Size(max = 100, message = "User name tối đa 100 ký tự!")
    private String userName;

    @Size(max = 100, message = "Full name tối đa 100 ký tự!")
    private String fullName;

    @NotNull(message = "Department không được để trống!")
    private Integer departmentId;

    @NotNull(message = "Position không được để trống!")
    private Integer positionId;
}

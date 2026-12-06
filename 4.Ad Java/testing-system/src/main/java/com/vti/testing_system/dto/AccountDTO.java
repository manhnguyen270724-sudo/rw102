package com.vti.testing_system.dto;

import com.vti.testing_system.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {
    private Integer id;
    private String email;
    private String username;
    private String fullName;
    private Integer departmentId;
    private String departmentName;
    private Date createDate;

    public static AccountDTO fromEntity(Account account) {
        Integer deptId = account.getDepartment() != null ? account.getDepartment().getId() : null;
        String deptName = account.getDepartment() != null ? account.getDepartment().getName() : null;
        return new AccountDTO(
                account.getId(),
                account.getEmail(),
                account.getUsername(),
                account.getFullName(),
                deptId,
                deptName,
                account.getCreateDate()
        );
    }
}

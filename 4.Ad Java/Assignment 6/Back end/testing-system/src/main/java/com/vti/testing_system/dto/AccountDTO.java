package com.vti.testing_system.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vti.testing_system.entity.Account;
import com.vti.testing_system.entity.Department;
import com.vti.testing_system.entity.Position;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Data Transfer Object representing an Account returned by the API.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {

    private Integer id;
    private String email;
    private String userName;
    private String fullName;
    private Integer departmentId;
    private String departmentName;
    private Integer positionId;
    private String positionName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createDate;

    /**
     * Converts an {@link Account} entity into an {@link AccountDTO}.
     *
     * @param account the persisted account entity
     * @return mapped DTO with flattened department and position fields
     */
    public static AccountDTO fromEntity(Account account) {
        if (account == null) {
            return null;
        }
        Department department = account.getDepartment();
        Position position = account.getPosition();

        Integer departmentId = department != null ? department.getId() : null;
        String departmentName = department != null ? department.getName() : null;
        Integer positionId = position != null ? position.getId() : null;
        String positionName = (position != null && position.getName() != null)
                ? position.getName().name()
                : null;

        return new AccountDTO(
                account.getId(),
                account.getEmail(),
                account.getUserName(),
                account.getFullName(),
                departmentId,
                departmentName,
                positionId,
                positionName,
                account.getCreateDate()
        );
    }
}

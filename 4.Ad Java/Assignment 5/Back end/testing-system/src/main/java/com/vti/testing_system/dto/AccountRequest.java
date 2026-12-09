package com.vti.testing_system.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountRequest {
    private String email;
    private String userName;
    private String fullName;
    private Integer departmentId;
    private Integer positionId;
}

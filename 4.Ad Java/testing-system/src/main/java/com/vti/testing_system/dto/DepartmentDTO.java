package com.vti.testing_system.dto;

import com.vti.testing_system.entity.Department;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDTO {
    private Integer id;
    private String name;

    public static DepartmentDTO fromEntity(Department department) {
        return new DepartmentDTO(department.getId(), department.getName());
    }
}

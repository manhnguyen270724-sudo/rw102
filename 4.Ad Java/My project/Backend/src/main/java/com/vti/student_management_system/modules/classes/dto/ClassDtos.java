package com.vti.student_management_system.modules.classes.dto;

import jakarta.validation.constraints.NotBlank;

public final class ClassDtos {

    public record ClassResponse(
            Integer classId,
            String className,
            String department,
            String academicYear,
            long studentCount
    ) {}

    public record ClassRequest(
            @NotBlank(message = "Tên lớp không được để trống") String className,
            @NotBlank(message = "Khoa / Viện không được để trống") String department,
            @NotBlank(message = "Niên khóa không được để trống") String academicYear
    ) {}
}

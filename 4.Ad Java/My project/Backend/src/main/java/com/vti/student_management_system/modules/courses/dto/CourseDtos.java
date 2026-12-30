package com.vti.student_management_system.modules.courses.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class CourseDtos {

    public record CourseResponse(
            Integer courseId,
            String courseCode,
            String courseName,
            Integer credits
    ) {}

    public record CourseRequest(
            @NotBlank(message = "Mã môn học không được để trống") String courseCode,
            @NotBlank(message = "Tên môn học không được để trống") String courseName,
            @NotNull(message = "Số tín chỉ không được để trống")
            @Min(value = 1, message = "Số tín chỉ tối thiểu là 1")
            @Max(value = 15, message = "Số tín chỉ tối đa là 15") Integer credits
    ) {}
}

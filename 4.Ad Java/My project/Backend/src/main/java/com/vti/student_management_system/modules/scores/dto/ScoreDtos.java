package com.vti.student_management_system.modules.scores.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public final class ScoreDtos {

    public record ScoreSheetRow(
            Integer scoreId,
            Integer studentId,
            String studentCode,
            String fullName,
            BigDecimal midtermScore,
            BigDecimal finalScore,
            BigDecimal totalScore,
            String letterGrade,
            Boolean passed
    ) {}

    public record ScoreEntryItem(
            @NotNull(message = "Thiếu studentId") Integer studentId,
            @DecimalMin(value = "0.0", message = "Điểm giữa kỳ phải từ 0 đến 10")
            @DecimalMax(value = "10.0", message = "Điểm giữa kỳ phải từ 0 đến 10")
            BigDecimal midtermScore,
            @DecimalMin(value = "0.0", message = "Điểm cuối kỳ phải từ 0 đến 10")
            @DecimalMax(value = "10.0", message = "Điểm cuối kỳ phải từ 0 đến 10")
            BigDecimal finalScore
    ) {}

    public record BatchSaveScoresRequest(
            @NotBlank(message = "Vui lòng chọn học kỳ") String semester,
            @NotNull(message = "Vui lòng chọn môn học") Integer courseId,
            @NotNull(message = "Vui lòng chọn lớp học") Integer classId,
            @NotEmpty(message = "Danh sách điểm không được rỗng")
            @Valid List<ScoreEntryItem> entries
    ) {}

    public record StudentScoreItem(
            Integer scoreId,
            String semester,
            String courseCode,
            String courseName,
            Integer credits,
            BigDecimal midtermScore,
            BigDecimal finalScore,
            BigDecimal totalScore,
            String letterGrade,
            Double gpa4,
            Boolean passed
    ) {}

    public record StudentTranscriptResponse(
            Double cumulativeGpa,
            Integer accumulatedCredits,
            String academicRank,
            List<String> semesters,
            List<StudentScoreItem> scores
    ) {}
}

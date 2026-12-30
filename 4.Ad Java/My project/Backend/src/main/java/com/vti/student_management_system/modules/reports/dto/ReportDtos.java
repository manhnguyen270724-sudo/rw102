package com.vti.student_management_system.modules.reports.dto;

import java.util.List;

public final class ReportDtos {

    public record ClassReportRow(
            Integer classId,
            String className,
            String department,
            long totalStudents,
            long excellentCount,
            long goodCount,
            long averageCount,
            long weakCount,
            double passRate
    ) {}

    public record ReportSummaryResponse(
            long totalStudents,
            long totalClasses,
            double passRate,
            double goodOrExcellentRate,
            long weakCount,
            List<ClassReportRow> classBreakdown
    ) {}
}

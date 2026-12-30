package com.vti.student_management_system.modules.reports.service;

import com.vti.student_management_system.common.util.AcademicCalculator;
import com.vti.student_management_system.modules.classes.entity.SchoolClass;
import com.vti.student_management_system.modules.classes.repository.SchoolClassRepository;
import com.vti.student_management_system.modules.reports.dto.ReportDtos.*;
import com.vti.student_management_system.modules.scores.entity.Score;
import com.vti.student_management_system.modules.scores.repository.ScoreRepository;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SchoolClassRepository classRepository;
    private final StudentRepository studentRepository;
    private final ScoreRepository scoreRepository;

    public ReportSummaryResponse getSummary(String semester, String department, Integer classId) {
        List<SchoolClass> classes = classRepository.findAll().stream()
                .filter(c -> department == null || department.isBlank() || department.equals(c.getDepartment()))
                .filter(c -> classId == null || classId.equals(c.getClassId()))
                .toList();

        List<Score> scores = scoreRepository.findForReport(semester, department, classId);
        Map<Integer, List<Score>> scoresByClass = scores.stream()
                .collect(Collectors.groupingBy(sc -> sc.getStudent().getSchoolClass().getClassId()));

        long totalStudentsAll = 0;
        long totalScoredStudentsAll = 0;
        long totalExcellentAndGood = 0;
        long totalWeakAll = 0;
        long totalScoreEntries = 0;
        long passedScoreEntries = 0;

        List<ClassReportRow> breakdown = new ArrayList<>();

        for (SchoolClass cl : classes) {
            long studentCount = studentRepository.countBySchoolClassClassId(cl.getClassId());
            totalStudentsAll += studentCount;

            List<Score> classScores = scoresByClass.getOrDefault(cl.getClassId(), List.of());
            Map<Integer, List<Score>> byStudent = classScores.stream()
                    .collect(Collectors.groupingBy(sc -> sc.getStudent().getStudentId()));

            long excellent = 0, good = 0, average = 0, weak = 0;

            for (List<Score> stScores : byStudent.values()) {
                double weightedSum = 0.0;
                int creditsSum = 0;
                for (Score sc : stScores) {
                    if (sc.getTotalScore() != null) {
                        int cr = sc.getCourse().getCredits();
                        weightedSum += AcademicCalculator.toGpa4(sc.getTotalScore()) * cr;
                        creditsSum += cr;
                    }
                }
                if (creditsSum > 0) {
                    double gpa = weightedSum / creditsSum;
                    String rank = AcademicCalculator.classifyGpa(gpa);
                    switch (rank) {
                        case "Giỏi" -> excellent++;
                        case "Khá" -> good++;
                        case "Trung bình" -> average++;
                        default -> weak++;
                    }
                }
            }

            long classTotalEntries = classScores.stream().filter(sc -> sc.getTotalScore() != null).count();
            long classPassedEntries = classScores.stream()
                    .filter(sc -> sc.getTotalScore() != null && AcademicCalculator.isPassed(sc.getTotalScore()))
                    .count();

            totalScoreEntries += classTotalEntries;
            passedScoreEntries += classPassedEntries;
            totalScoredStudentsAll += (excellent + good + average + weak);
            totalExcellentAndGood += (excellent + good);
            totalWeakAll += weak;

            double classPassRate = classTotalEntries > 0
                    ? round1((double) classPassedEntries * 100.0 / classTotalEntries)
                    : 0.0;

            breakdown.add(new ClassReportRow(
                    cl.getClassId(),
                    cl.getClassName(),
                    cl.getDepartment(),
                    studentCount,
                    excellent,
                    good,
                    average,
                    weak,
                    classPassRate
            ));
        }

        double overallPassRate = totalScoreEntries > 0
                ? round1((double) passedScoreEntries * 100.0 / totalScoreEntries)
                : 0.0;
        double goodOrExcellentRate = totalScoredStudentsAll > 0
                ? round1((double) totalExcellentAndGood * 100.0 / totalScoredStudentsAll)
                : 0.0;

        return new ReportSummaryResponse(
                totalStudentsAll,
                classes.size(),
                overallPassRate,
                goodOrExcellentRate,
                totalWeakAll,
                breakdown
        );
    }

    public byte[] exportCsv(String semester, String department, Integer classId) {
        ReportSummaryResponse summary = getSummary(semester, department, classId);
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM for Excel Vietnamese support
        sb.append("Lớp,Khoa / Viện,Tổng SV,Giỏi,Khá,Trung bình,Yếu,Tỷ lệ đạt (%)\n");
        for (ClassReportRow row : summary.classBreakdown()) {
            sb.append(escapeCsv(row.className())).append(',')
                    .append(escapeCsv(row.department())).append(',')
                    .append(row.totalStudents()).append(',')
                    .append(row.excellentCount()).append(',')
                    .append(row.goodCount()).append(',')
                    .append(row.averageCount()).append(',')
                    .append(row.weakCount()).append(',')
                    .append(row.passRate()).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}

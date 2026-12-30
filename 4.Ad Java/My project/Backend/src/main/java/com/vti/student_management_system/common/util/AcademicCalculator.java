package com.vti.student_management_system.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Academic calculation rules:
 * - Total score = 30% midterm + 70% final (rounded to 2 decimals)
 * - Pass threshold: total_score >= 4.0
 * - 10-point to 4.0-point GPA scale
 * - Academic rank based on 4.0 GPA
 */
public final class AcademicCalculator {

    public static final BigDecimal MIDTERM_WEIGHT = new BigDecimal("0.30");
    public static final BigDecimal FINAL_WEIGHT = new BigDecimal("0.70");
    public static final BigDecimal PASS_THRESHOLD = new BigDecimal("4.00");

    private AcademicCalculator() {
    }

    public static BigDecimal calculateTotalScore(BigDecimal midterm, BigDecimal finalScore) {
        if (midterm == null || finalScore == null) {
            return null;
        }
        return midterm.multiply(MIDTERM_WEIGHT)
                .add(finalScore.multiply(FINAL_WEIGHT))
                .setScale(2, RoundingMode.HALF_UP);
    }

    public static boolean isPassed(BigDecimal totalScore) {
        return totalScore != null && totalScore.compareTo(PASS_THRESHOLD) >= 0;
    }

    public static double toGpa4(BigDecimal totalScore) {
        if (totalScore == null) {
            return 0.0;
        }
        double s = totalScore.doubleValue();
        if (s >= 8.5) return 4.0;
        if (s >= 8.0) return 3.5;
        if (s >= 7.0) return 3.0;
        if (s >= 6.5) return 2.5;
        if (s >= 5.5) return 2.0;
        if (s >= 5.0) return 1.5;
        if (s >= 4.0) return 1.0;
        return 0.0;
    }

    public static String toLetterGrade(BigDecimal totalScore) {
        if (totalScore == null) return "-";
        double s = totalScore.doubleValue();
        if (s >= 8.5) return "A";
        if (s >= 8.0) return "B+";
        if (s >= 7.0) return "B";
        if (s >= 6.5) return "C+";
        if (s >= 5.5) return "C";
        if (s >= 5.0) return "D+";
        if (s >= 4.0) return "D";
        return "F";
    }

    public static String classifyGpa(Double gpa4) {
        if (gpa4 == null) return "Chưa có điểm";
        if (gpa4 >= 3.2) return "Giỏi";
        if (gpa4 >= 2.5) return "Khá";
        if (gpa4 >= 2.0) return "Trung bình";
        return "Yếu";
    }
}

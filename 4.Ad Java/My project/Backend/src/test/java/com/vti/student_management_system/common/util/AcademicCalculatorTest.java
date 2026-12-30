package com.vti.student_management_system.common.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AcademicCalculatorTest {

    @Test
    void calculateTotalScore_uses30MidtermAnd70Final() {
        BigDecimal total = AcademicCalculator.calculateTotalScore(new BigDecimal("8.0"), new BigDecimal("9.0"));
        assertEquals(new BigDecimal("8.70"), total);
    }

    @Test
    void isPassed_thresholdIsFourPointZero() {
        assertTrue(AcademicCalculator.isPassed(new BigDecimal("4.00")));
        assertFalse(AcademicCalculator.isPassed(new BigDecimal("3.99")));
    }

    @Test
    void gpaAndRankClassification() {
        assertEquals(4.0, AcademicCalculator.toGpa4(new BigDecimal("8.50")));
        assertEquals("A", AcademicCalculator.toLetterGrade(new BigDecimal("8.50")));
        assertEquals("Giỏi", AcademicCalculator.classifyGpa(3.5));
        assertEquals("Khá", AcademicCalculator.classifyGpa(2.8));
        assertEquals("Trung bình", AcademicCalculator.classifyGpa(2.1));
        assertEquals("Yếu", AcademicCalculator.classifyGpa(1.5));
    }
}

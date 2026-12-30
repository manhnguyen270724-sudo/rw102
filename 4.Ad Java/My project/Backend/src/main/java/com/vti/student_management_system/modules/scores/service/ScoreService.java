package com.vti.student_management_system.modules.scores.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.common.util.AcademicCalculator;
import com.vti.student_management_system.modules.courses.entity.Course;
import com.vti.student_management_system.modules.courses.repository.CourseRepository;
import com.vti.student_management_system.modules.scores.dto.ScoreDtos.*;
import com.vti.student_management_system.modules.scores.entity.Score;
import com.vti.student_management_system.modules.scores.repository.ScoreRepository;
import com.vti.student_management_system.modules.students.entity.Student;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScoreService {

    private final ScoreRepository scoreRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public List<ScoreSheetRow> getScoreSheet(String semester, Integer courseId, Integer classId) {
        List<Student> students = studentRepository.findBySchoolClassClassIdOrderByStudentCodeAsc(classId);
        List<Score> existing = scoreRepository.findByClassAndCourseAndSemester(classId, courseId, semester);
        Map<Integer, Score> scoreByStudent = existing.stream()
                .collect(Collectors.toMap(sc -> sc.getStudent().getStudentId(), Function.identity()));

        List<ScoreSheetRow> rows = new ArrayList<>();
        for (Student st : students) {
            Score sc = scoreByStudent.get(st.getStudentId());
            if (sc != null) {
                BigDecimal total = sc.getTotalScore();
                rows.add(new ScoreSheetRow(
                        sc.getScoreId(),
                        st.getStudentId(),
                        st.getStudentCode(),
                        st.getFullName(),
                        sc.getMidtermScore(),
                        sc.getFinalScore(),
                        total,
                        AcademicCalculator.toLetterGrade(total),
                        total != null ? AcademicCalculator.isPassed(total) : null
                ));
            } else {
                rows.add(new ScoreSheetRow(
                        null,
                        st.getStudentId(),
                        st.getStudentCode(),
                        st.getFullName(),
                        null,
                        null,
                        null,
                        "-",
                        null
                ));
            }
        }
        return rows;
    }

    @Transactional
    public List<ScoreSheetRow> saveBatch(BatchSaveScoresRequest req) {
        String semester = req.semester().trim();
        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + req.courseId()));

        for (ScoreEntryItem item : req.entries()) {
            if (item.midtermScore() == null && item.finalScore() == null) {
                continue;
            }
            if (item.midtermScore() == null || item.finalScore() == null) {
                throw new BadRequestException("Vui lòng nhập đầy đủ cả điểm giữa kỳ và điểm cuối kỳ.");
            }
            Student student = studentRepository.findById(item.studentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + item.studentId()));

            BigDecimal total = AcademicCalculator.calculateTotalScore(item.midtermScore(), item.finalScore());

            Score score = scoreRepository
                    .findByStudentStudentIdAndCourseCourseIdAndSemester(student.getStudentId(), course.getCourseId(), semester)
                    .orElseGet(() -> Score.builder()
                            .student(student)
                            .course(course)
                            .semester(semester)
                            .build());

            score.setMidtermScore(item.midtermScore().setScale(2, RoundingMode.HALF_UP));
            score.setFinalScore(item.finalScore().setScale(2, RoundingMode.HALF_UP));
            score.setTotalScore(total);
            scoreRepository.save(score);
        }

        return getScoreSheet(semester, req.courseId(), req.classId());
    }

    public List<String> getSemesters() {
        Set<String> semesters = new LinkedHashSet<>(scoreRepository.findDistinctSemesters());
        semesters.add("2025-2026 HK2");
        semesters.add("2025-2026 HK1");
        semesters.add("2024-2025 HK2");
        semesters.add("2024-2025 HK1");
        return new ArrayList<>(semesters);
    }

    public StudentTranscriptResponse getMyTranscript(Integer accountId, String semester) {
        Student student = studentRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên."));

        List<Score> allScores = scoreRepository.findByStudentAndOptionalSemester(student.getStudentId(), null);
        List<Score> filteredScores = (semester == null || semester.isBlank())
                ? allScores
                : allScores.stream().filter(s -> semester.equals(s.getSemester())).toList();

        double weightedSum = 0.0;
        int totalCredits = 0;
        int accumulatedCredits = 0;

        for (Score sc : allScores) {
            if (sc.getTotalScore() != null) {
                int credits = sc.getCourse().getCredits();
                weightedSum += AcademicCalculator.toGpa4(sc.getTotalScore()) * credits;
                totalCredits += credits;
                if (AcademicCalculator.isPassed(sc.getTotalScore())) {
                    accumulatedCredits += credits;
                }
            }
        }

        Double cumulativeGpa = totalCredits > 0
                ? BigDecimal.valueOf(weightedSum / totalCredits).setScale(2, RoundingMode.HALF_UP).doubleValue()
                : null;
        String rank = AcademicCalculator.classifyGpa(cumulativeGpa);

        List<String> semesters = allScores.stream()
                .map(Score::getSemester)
                .distinct()
                .toList();

        List<StudentScoreItem> items = filteredScores.stream()
                .map(sc -> new StudentScoreItem(
                        sc.getScoreId(),
                        sc.getSemester(),
                        sc.getCourse().getCourseCode(),
                        sc.getCourse().getCourseName(),
                        sc.getCourse().getCredits(),
                        sc.getMidtermScore(),
                        sc.getFinalScore(),
                        sc.getTotalScore(),
                        AcademicCalculator.toLetterGrade(sc.getTotalScore()),
                        sc.getTotalScore() != null ? AcademicCalculator.toGpa4(sc.getTotalScore()) : null,
                        sc.getTotalScore() != null ? AcademicCalculator.isPassed(sc.getTotalScore()) : null
                ))
                .toList();

        return new StudentTranscriptResponse(cumulativeGpa, accumulatedCredits, rank, semesters, items);
    }
}

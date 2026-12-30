package com.vti.student_management_system.modules.scores.repository;

import com.vti.student_management_system.modules.scores.entity.Score;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ScoreRepository extends JpaRepository<Score, Integer> {

    Optional<Score> findByStudentStudentIdAndCourseCourseIdAndSemester(
            Integer studentId, Integer courseId, String semester);

    @Query("""
            SELECT sc FROM Score sc
            JOIN FETCH sc.student st
            JOIN FETCH sc.course c
            WHERE st.schoolClass.classId = :classId
              AND c.courseId = :courseId
              AND sc.semester = :semester
            """)
    List<Score> findByClassAndCourseAndSemester(@Param("classId") Integer classId,
                                                @Param("courseId") Integer courseId,
                                                @Param("semester") String semester);

    @Query("""
            SELECT sc FROM Score sc
            JOIN FETCH sc.course c
            WHERE sc.student.studentId = :studentId
              AND (:semester IS NULL OR :semester = '' OR sc.semester = :semester)
            ORDER BY sc.semester DESC, c.courseCode ASC
            """)
    List<Score> findByStudentAndOptionalSemester(@Param("studentId") Integer studentId,
                                                 @Param("semester") String semester);

    @Query("""
            SELECT sc FROM Score sc
            JOIN FETCH sc.student st
            JOIN FETCH st.schoolClass cl
            JOIN FETCH sc.course c
            WHERE (:semester IS NULL OR :semester = '' OR sc.semester = :semester)
              AND (:department IS NULL OR :department = '' OR cl.department = :department)
              AND (:classId IS NULL OR cl.classId = :classId)
            """)
    List<Score> findForReport(@Param("semester") String semester,
                              @Param("department") String department,
                              @Param("classId") Integer classId);

    @Query("SELECT DISTINCT sc.semester FROM Score sc ORDER BY sc.semester DESC")
    List<String> findDistinctSemesters();

    void deleteByStudentStudentId(Integer studentId);

    void deleteByCourseCourseId(Integer courseId);
}

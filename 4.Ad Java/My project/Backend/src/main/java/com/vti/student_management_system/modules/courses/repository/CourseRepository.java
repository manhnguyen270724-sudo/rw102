package com.vti.student_management_system.modules.courses.repository;

import com.vti.student_management_system.modules.courses.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Integer> {

    boolean existsByCourseCode(String courseCode);

    boolean existsByCourseCodeAndCourseIdNot(String courseCode, Integer courseId);

    @Query("""
            SELECT c FROM Course c
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:credits IS NULL OR c.credits = :credits)
            """)
    Page<Course> search(@Param("keyword") String keyword,
                        @Param("credits") Integer credits,
                        Pageable pageable);
}

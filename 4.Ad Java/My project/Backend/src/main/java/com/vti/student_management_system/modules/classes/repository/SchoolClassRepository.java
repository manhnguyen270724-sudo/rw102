package com.vti.student_management_system.modules.classes.repository;

import com.vti.student_management_system.modules.classes.entity.SchoolClass;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Integer> {

    boolean existsByClassName(String className);

    boolean existsByClassNameAndClassIdNot(String className, Integer classId);

    @Query("""
            SELECT c FROM SchoolClass c
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(c.className) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.department) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:academicYear IS NULL OR :academicYear = '' OR c.academicYear = :academicYear)
            """)
    Page<SchoolClass> search(@Param("keyword") String keyword,
                             @Param("academicYear") String academicYear,
                             Pageable pageable);

    @Query("SELECT DISTINCT c.academicYear FROM SchoolClass c ORDER BY c.academicYear DESC")
    List<String> findDistinctAcademicYears();

    @Query("SELECT DISTINCT c.department FROM SchoolClass c ORDER BY c.department ASC")
    List<String> findDistinctDepartments();
}

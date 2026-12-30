package com.vti.student_management_system.modules.students.repository;

import com.vti.student_management_system.modules.students.entity.Student;
import com.vti.student_management_system.modules.students.entity.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    boolean existsByStudentCode(String studentCode);

    boolean existsByStudentCodeAndStudentIdNot(String studentCode, Integer studentId);

    Optional<Student> findByAccountAccountId(Integer accountId);

    long countBySchoolClassClassId(Integer classId);

    List<Student> findBySchoolClassClassIdOrderByStudentCodeAsc(Integer classId);

    @Query("""
            SELECT s FROM Student s
            JOIN FETCH s.schoolClass c
            JOIN FETCH s.account a
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:classId IS NULL OR c.classId = :classId)
              AND (:status IS NULL OR s.status = :status)
            """)
    Page<Student> search(@Param("keyword") String keyword,
                         @Param("classId") Integer classId,
                         @Param("status") StudentStatus status,
                         Pageable pageable);
}

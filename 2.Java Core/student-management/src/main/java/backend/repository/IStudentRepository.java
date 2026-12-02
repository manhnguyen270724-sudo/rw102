package backend.repository;

import entity.Student;

import java.util.List;

public interface IStudentRepository {
    List<Student> findAllStudents();

    boolean existsByEmail(String email);

    boolean existsByStudentId(int studentId);

    boolean existsByMajorId(int majorId);

    int insertStudent(Student student);

    int updateMajorByStudentId(int studentId, int majorId);

    int deleteById(int studentId);

    List<Student> findByMajorName(String majorName);
}

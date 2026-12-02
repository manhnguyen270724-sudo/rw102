package backend.service;

import entity.Student;

import java.time.LocalDate;
import java.util.List;

public interface IStudentService {
    List<Student> getAllStudents();

    void addStudent(String fullName, String email, LocalDate dateOfBirth, int majorId);

    int updateStudentMajor(int studentId, int majorId);

    void deleteStudentById(int studentId);

    List<Student> findStudentsByMajorName(String majorName);

    void validatePassword(String password);
}

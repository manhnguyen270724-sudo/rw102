package backend.controller;

import backend.service.IStudentService;
import backend.service.StudentService;
import entity.Student;

import java.time.LocalDate;
import java.util.List;

public class StudentController {
    private final IStudentService studentService;

    public StudentController() {
        this.studentService = new StudentService();
    }

    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    public void addStudent(String fullName, String email, LocalDate dateOfBirth, int majorId) {
        studentService.addStudent(fullName, email, dateOfBirth, majorId);
    }

    public int updateStudentMajor(int studentId, int majorId) {
        return studentService.updateStudentMajor(studentId, majorId);
    }

    public void deleteStudentById(int studentId) {
        studentService.deleteStudentById(studentId);
    }

    public List<Student> findStudentsByMajorName(String majorName) {
        return studentService.findStudentsByMajorName(majorName);
    }

    public void validatePassword(String password) {
        studentService.validatePassword(password);
    }
}

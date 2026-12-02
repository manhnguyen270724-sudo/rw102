package backend.service;

import backend.repository.IMajorRepository;
import backend.repository.IStudentRepository;
import backend.repository.MajorRepository;
import backend.repository.StudentRepository;
import entity.Student;
import exception.ValidationException;

import java.time.LocalDate;
import java.util.List;

public class StudentService implements IStudentService {
    private final IStudentRepository studentRepository;
    private final IMajorRepository majorRepository;

    public StudentService() {
        this.studentRepository = new StudentRepository();
        this.majorRepository = new MajorRepository();
    }

    @Override
    public List<Student> getAllStudents() {
        return studentRepository.findAllStudents();
    }

    @Override
    public void addStudent(String fullName, String email, LocalDate dateOfBirth, int majorId) {
        if (fullName == null || fullName.isBlank()) {
            throw new ValidationException("Họ tên không được để trống.");
        }
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email không được để trống.");
        }
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new ValidationException("Email không hợp lệ.");
        }
        if (dateOfBirth == null) {
            throw new ValidationException("Ngày sinh không hợp lệ.");
        }
        if (!majorRepository.existsById(majorId)) {
            throw new ValidationException("Chuyên ngành không tồn tại.");
        }
        if (studentRepository.existsByEmail(email.trim())) {
            throw new ValidationException("Email đã tồn tại trong hệ thống.");
        }

        Student student = new Student();
        student.setFullName(fullName.trim());
        student.setEmail(email.trim());
        student.setDateOfBirth(dateOfBirth);
        student.setMajorId(majorId);

        int result = studentRepository.insertStudent(student);
        if (result == 0) {
            throw new ValidationException("Thêm sinh viên thất bại. Vui lòng kiểm tra lại dữ liệu.");
        }
    }

    @Override
    public int updateStudentMajor(int studentId, int majorId) {
        if (!studentRepository.existsByStudentId(studentId)) {
            throw new ValidationException("Sinh viên không tồn tại.");
        }
        if (!majorRepository.existsById(majorId)) {
            throw new ValidationException("Chuyên ngành không tồn tại.");
        }

        int result = studentRepository.updateMajorByStudentId(studentId, majorId);
        if (result == 0) {
            throw new ValidationException("Cập nhật chuyên ngành thất bại.");
        }
        return result;
    }

    @Override
    public void deleteStudentById(int studentId) {
        if (!studentRepository.existsByStudentId(studentId)) {
            throw new ValidationException("Sinh viên không tồn tại.");
        }

        int result = studentRepository.deleteById(studentId);
        if (result == 0) {
            throw new ValidationException("Xóa sinh viên thất bại.");
        }
    }

    @Override
    public List<Student> findStudentsByMajorName(String majorName) {
        if (majorName == null || majorName.isBlank()) {
            throw new ValidationException("Tên chuyên ngành không được để trống.");
        }
        return studentRepository.findByMajorName(majorName.trim());
    }

    @Override
    public void validatePassword(String password) {
        List<String> errors = PasswordValidator.validate(password);
        if (!errors.isEmpty()) {
            throw new ValidationException(String.join("; ", errors));
        }
    }
}

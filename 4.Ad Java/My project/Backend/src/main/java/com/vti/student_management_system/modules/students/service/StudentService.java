package com.vti.student_management_system.modules.students.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.entity.AccountStatus;
import com.vti.student_management_system.modules.accounts.entity.Role;
import com.vti.student_management_system.modules.accounts.repository.AccountRepository;
import com.vti.student_management_system.modules.classes.entity.SchoolClass;
import com.vti.student_management_system.modules.classes.repository.SchoolClassRepository;
import com.vti.student_management_system.modules.scores.repository.ScoreRepository;
import com.vti.student_management_system.modules.students.dto.StudentDtos.*;
import com.vti.student_management_system.modules.students.entity.Student;
import com.vti.student_management_system.modules.students.entity.StudentStatus;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final AccountRepository accountRepository;
    private final SchoolClassRepository classRepository;
    private final ScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    public Page<StudentResponse> search(String keyword, Integer classId, StudentStatus status, Pageable pageable) {
        return studentRepository.search(keyword, classId, status, pageable).map(this::toDto);
    }

    public StudentResponse getById(Integer id) {
        return toDto(findById(id));
    }

    public StudentResponse getMyProfile(Integer accountId) {
        Student student = studentRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên cho tài khoản hiện tại."));
        return toDto(student);
    }

    @Transactional
    public StudentResponse updateMyProfile(Integer accountId, UpdateMyProfileRequest req) {
        Student student = studentRepository.findByAccountAccountId(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hồ sơ sinh viên cho tài khoản hiện tại."));
        if (req.dob() != null) student.setDob(req.dob());
        if (req.gender() != null) student.setGender(req.gender());
        if (req.phone() != null) student.setPhone(req.phone().trim());
        if (req.address() != null) student.setAddress(req.address().trim());
        return toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse create(StudentRequest req) {
        String code = req.studentCode().trim().toUpperCase();
        String email = req.email().trim().toLowerCase();

        if (studentRepository.existsByStudentCode(code)) {
            throw new BadRequestException("Mã sinh viên đã tồn tại: " + code);
        }
        if (accountRepository.existsByUsername(code)) {
            throw new BadRequestException("Tên đăng nhập tương ứng mã sinh viên đã tồn tại: " + code);
        }
        if (accountRepository.existsByEmail(email)) {
            throw new BadRequestException("Email tài khoản đã tồn tại: " + email);
        }

        SchoolClass schoolClass = classRepository.findById(req.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học với ID: " + req.classId()));

        String rawPassword = StringUtils.hasText(req.password()) ? req.password().trim() : "123456";

        Account account = Account.builder()
                .username(code)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.STUDENT)
                .status(AccountStatus.ACTIVE)
                .build();
        account = accountRepository.save(account);

        Student student = Student.builder()
                .account(account)
                .schoolClass(schoolClass)
                .studentCode(code)
                .fullName(req.fullName().trim())
                .dob(req.dob())
                .gender(req.gender())
                .phone(req.phone() != null ? req.phone().trim() : null)
                .address(req.address() != null ? req.address().trim() : null)
                .status(req.status())
                .build();

        return toDto(studentRepository.save(student));
    }

    @Transactional
    public StudentResponse update(Integer id, StudentRequest req) {
        Student student = findById(id);
        String code = req.studentCode().trim().toUpperCase();
        String email = req.email().trim().toLowerCase();

        if (studentRepository.existsByStudentCodeAndStudentIdNot(code, id)) {
            throw new BadRequestException("Mã sinh viên đã tồn tại: " + code);
        }

        Account account = student.getAccount();
        if (!account.getEmail().equalsIgnoreCase(email) && accountRepository.existsByEmail(email)) {
            throw new BadRequestException("Email tài khoản đã tồn tại: " + email);
        }
        if (!account.getUsername().equalsIgnoreCase(code) && accountRepository.existsByUsername(code)) {
            throw new BadRequestException("Tên đăng nhập đã tồn tại: " + code);
        }

        SchoolClass schoolClass = classRepository.findById(req.classId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học với ID: " + req.classId()));

        account.setUsername(code);
        account.setEmail(email);
        accountRepository.save(account);

        student.setSchoolClass(schoolClass);
        student.setStudentCode(code);
        student.setFullName(req.fullName().trim());
        student.setDob(req.dob());
        student.setGender(req.gender());
        student.setPhone(req.phone() != null ? req.phone().trim() : null);
        student.setAddress(req.address() != null ? req.address().trim() : null);
        student.setStatus(req.status());

        return toDto(studentRepository.save(student));
    }

    @Transactional
    public void delete(Integer id) {
        Student student = findById(id);
        Account account = student.getAccount();
        scoreRepository.deleteByStudentStudentId(id);
        studentRepository.delete(student);
        if (account != null) {
            accountRepository.delete(account);
        }
    }

    private Student findById(Integer id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sinh viên với ID: " + id));
    }

    private StudentResponse toDto(Student s) {
        SchoolClass c = s.getSchoolClass();
        Account a = s.getAccount();
        return new StudentResponse(
                s.getStudentId(),
                a.getAccountId(),
                a.getUsername(),
                a.getEmail(),
                c.getClassId(),
                c.getClassName(),
                c.getDepartment(),
                c.getAcademicYear(),
                s.getStudentCode(),
                s.getFullName(),
                s.getDob(),
                s.getGender(),
                s.getPhone(),
                s.getAddress(),
                s.getStatus()
        );
    }
}

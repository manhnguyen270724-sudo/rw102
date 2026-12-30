package com.vti.student_management_system.common.config;

import com.vti.student_management_system.common.util.AcademicCalculator;
import com.vti.student_management_system.modules.accounts.entity.Account;
import com.vti.student_management_system.modules.accounts.entity.AccountStatus;
import com.vti.student_management_system.modules.accounts.entity.Role;
import com.vti.student_management_system.modules.accounts.repository.AccountRepository;
import com.vti.student_management_system.modules.classes.entity.SchoolClass;
import com.vti.student_management_system.modules.classes.repository.SchoolClassRepository;
import com.vti.student_management_system.modules.courses.entity.Course;
import com.vti.student_management_system.modules.courses.repository.CourseRepository;
import com.vti.student_management_system.modules.scores.entity.Score;
import com.vti.student_management_system.modules.scores.repository.ScoreRepository;
import com.vti.student_management_system.modules.students.entity.Gender;
import com.vti.student_management_system.modules.students.entity.Student;
import com.vti.student_management_system.modules.students.entity.StudentStatus;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;
    private final SchoolClassRepository classRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final ScoreRepository scoreRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (accountRepository.count() > 0) {
            return;
        }

        accountRepository.save(Account.builder()
                .username("admin")
                .email("admin@sms.edu.vn")
                .passwordHash(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .status(AccountStatus.ACTIVE)
                .build());

        accountRepository.save(Account.builder()
                .username("teacher1")
                .email("teacher1@sms.edu.vn")
                .passwordHash(passwordEncoder.encode("teacher123"))
                .role(Role.TEACHER)
                .status(AccountStatus.ACTIVE)
                .build());

        SchoolClass c1 = classRepository.save(SchoolClass.builder()
                .className("CNTT01-K24")
                .department("Công nghệ Thông tin")
                .academicYear("2024-2028")
                .build());
        SchoolClass c2 = classRepository.save(SchoolClass.builder()
                .className("KTPM01-K24")
                .department("Công nghệ Thông tin")
                .academicYear("2024-2028")
                .build());
        SchoolClass c3 = classRepository.save(SchoolClass.builder()
                .className("QTKD01-K23")
                .department("Quản trị Kinh doanh")
                .academicYear("2023-2027")
                .build());

        Course m1 = courseRepository.save(Course.builder().courseCode("INT101").courseName("Lập trình Java nâng cao").credits(4).build());
        Course m2 = courseRepository.save(Course.builder().courseCode("INT102").courseName("Cơ sở dữ liệu").credits(3).build());
        Course m3 = courseRepository.save(Course.builder().courseCode("INT103").courseName("Phát triển ứng dụng Web").credits(3).build());
        Course m4 = courseRepository.save(Course.builder().courseCode("MAT101").courseName("Toán rời rạc").credits(3).build());
        Course m5 = courseRepository.save(Course.builder().courseCode("ECO101").courseName("Nguyên lý Quản trị").credits(2).build());

        Student s1 = createStudent("SV2024001", "Nguyễn Minh Anh", "sv2024001@student.edu.vn", c1, LocalDate.of(2006, 3, 15), Gender.FEMALE, "0912345601", "Hà Nội", StudentStatus.STUDYING);
        Student s2 = createStudent("SV2024002", "Trần Quốc Bảo", "sv2024002@student.edu.vn", c1, LocalDate.of(2006, 7, 22), Gender.MALE, "0912345602", "Hải Phòng", StudentStatus.STUDYING);
        Student s3 = createStudent("SV2024003", "Lê Hoàng Nam", "sv2024003@student.edu.vn", c1, LocalDate.of(2006, 11, 5), Gender.MALE, "0912345603", "Đà Nẵng", StudentStatus.RESERVED);
        Student s4 = createStudent("SV2024004", "Phạm Thu Hà", "sv2024004@student.edu.vn", c2, LocalDate.of(2006, 1, 19), Gender.FEMALE, "0912345604", "Hà Nội", StudentStatus.STUDYING);
        Student s5 = createStudent("SV2024005", "Vũ Đức Thịnh", "sv2024005@student.edu.vn", c2, LocalDate.of(2006, 5, 30), Gender.MALE, "0912345605", "Nam Định", StudentStatus.STUDYING);
        Student s6 = createStudent("SV2023001", "Đỗ Khánh Linh", "sv2023001@student.edu.vn", c3, LocalDate.of(2005, 9, 12), Gender.FEMALE, "0912345606", "TP. Hồ Chí Minh", StudentStatus.STUDYING);

        List<Score> scores = List.of(
                buildScore(s1, m1, "2025-2026 HK1", "9.00", "8.80"),
                buildScore(s1, m2, "2025-2026 HK1", "8.50", "8.70"),
                buildScore(s1, m3, "2025-2026 HK2", "9.20", "9.00"),
                buildScore(s2, m1, "2025-2026 HK1", "7.50", "7.20"),
                buildScore(s2, m2, "2025-2026 HK1", "6.80", "7.50"),
                buildScore(s3, m1, "2025-2026 HK1", "3.50", "3.20"),
                buildScore(s3, m4, "2025-2026 HK1", "4.00", "3.80"),
                buildScore(s4, m1, "2025-2026 HK1", "8.20", "8.50"),
                buildScore(s4, m3, "2025-2026 HK2", "8.00", "8.60"),
                buildScore(s5, m1, "2025-2026 HK1", "6.00", "5.80"),
                buildScore(s5, m2, "2025-2026 HK1", "5.50", "6.20"),
                buildScore(s6, m5, "2025-2026 HK1", "8.50", "9.00"),
                buildScore(s6, m2, "2025-2026 HK1", "7.80", "8.20")
        );
        scoreRepository.saveAll(scores);
    }

    private Student createStudent(String code, String name, String email, SchoolClass schoolClass,
                                  LocalDate dob, Gender gender, String phone, String address, StudentStatus status) {
        Account acc = accountRepository.save(Account.builder()
                .username(code)
                .email(email)
                .passwordHash(passwordEncoder.encode("123456"))
                .role(Role.STUDENT)
                .status(AccountStatus.ACTIVE)
                .build());
        return studentRepository.save(Student.builder()
                .account(acc)
                .schoolClass(schoolClass)
                .studentCode(code)
                .fullName(name)
                .dob(dob)
                .gender(gender)
                .phone(phone)
                .address(address)
                .status(status)
                .build());
    }

    private Score buildScore(Student s, Course c, String semester, String mid, String fin) {
        BigDecimal m = new BigDecimal(mid);
        BigDecimal f = new BigDecimal(fin);
        return Score.builder()
                .student(s)
                .course(c)
                .semester(semester)
                .midtermScore(m)
                .finalScore(f)
                .totalScore(AcademicCalculator.calculateTotalScore(m, f))
                .build();
    }
}

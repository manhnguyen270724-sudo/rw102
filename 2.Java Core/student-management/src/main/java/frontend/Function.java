package frontend;

import backend.controller.AccountController;
import backend.controller.StudentController;
import entity.Account;
import entity.Student;
import exception.ValidationException;
import utils.ScannerUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Function {
    private final AccountController accountController;
    private final StudentController studentController;
    private final Scanner scanner;

    public Function() {
        this.accountController = new AccountController();
        this.studentController = new StudentController();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        Account loggedInAccount = loginProcess();
        if (loggedInAccount == null) {
            System.out.println("Chương trình kết thúc.");
            return;
        }

        System.out.println("Xin chào, " + loggedInAccount.getFullName() + "!");
        showMenuLoop();
    }

    private Account loginProcess() {
        while (true) {
            System.out.println("===== ĐĂNG NHẬP =====");
            System.out.println("Nhập 0 ở email để thoát chương trình.");
            String email = ScannerUtils.readNonEmpty(scanner, "Email: ").trim();
            if ("0".equals(email)) {
                return null;
            }

            System.out.println("Nhập 0 ở password để thoát chương trình.");
            String password = ScannerUtils.readNonEmpty(scanner, "Password: ").trim();
            if ("0".equals(password)) {
                return null;
            }

            try {
                return accountController.login(email, password);
            } catch (ValidationException e) {
                System.out.println("Đăng nhập thất bại: " + e.getMessage());
            }
        }
    }

    private void showMenuLoop() {
        while (true) {
            showMenu();
            int choice = ScannerUtils.readInt(scanner, "Chọn chức năng: ");
            switch (choice) {
                case 1 -> displayStudents();
                case 2 -> addStudent();
                case 3 -> updateStudentMajor();
                case 4 -> deleteStudent();
                case 5 -> findStudentsByMajorName();
                case 6 -> validatePasswordFlow();
                case 0 -> {
                    System.out.println("Đăng xuất thành công. Tạm biệt!");
                    return;
                }
                default -> System.out.println("Lựa chọn không hợp lệ. Vui lòng chọn lại.");
            }
        }
    }

    private void showMenu() {
        System.out.println("========== STUDENT MANAGEMENT ==========");
        System.out.println("1. Hiển thị danh sách sinh viên");
        System.out.println("2. Thêm mới sinh viên");
        System.out.println("3. Cập nhật chuyên ngành cho sinh viên");
        System.out.println("4. Xóa sinh viên theo ID");
        System.out.println("5. Tìm kiếm sinh viên theo chuyên ngành");
        System.out.println("6. Kiểm tra password hợp lệ");
        System.out.println("0. Đăng xuất / Thoát");
        System.out.println("========================================");
    }

    private void displayStudents() {
        List<Student> students = studentController.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("Không có sinh viên nào.");
            return;
        }

        System.out.println("\nDanh sách sinh viên:");
        System.out.printf("%-8s %-25s %-30s %-12s %-20s%n", "ID", "Họ tên", "Email", "Ngày sinh", "Chuyên ngành");
        for (Student student : students) {
            String dateOfBirth = student.getDateOfBirth() == null ? "N/A" : student.getDateOfBirth().toString();
            String majorName = student.getMajorName() == null ? "Chưa có" : student.getMajorName();
            System.out.printf("%-8d %-25s %-30s %-12s %-20s%n",
                    student.getStudentId(),
                    student.getFullName(),
                    student.getEmail(),
                    dateOfBirth,
                    majorName);
        }
    }

    private void addStudent() {
        try {
            String fullName = ScannerUtils.readNonEmpty(scanner, "Họ tên: ");
            String email = ScannerUtils.readNonEmpty(scanner, "Email: ");
            LocalDate dateOfBirth = ScannerUtils.readDate(scanner, "Ngày sinh (yyyy-MM-dd): ");
            int majorId = ScannerUtils.readInt(scanner, "ID chuyên ngành: ");

            studentController.addStudent(fullName, email, dateOfBirth, majorId);
            System.out.println("Thêm sinh viên thành công.");
        } catch (ValidationException e) {
            System.out.println("Thêm sinh viên thất bại: " + e.getMessage());
        }
    }

    private void updateStudentMajor() {
        try {
            int studentId = ScannerUtils.readInt(scanner, "Nhập student_id: ");
            int majorId = ScannerUtils.readInt(scanner, "Nhập major_id mới: ");
            int updatedRows = studentController.updateStudentMajor(studentId, majorId);
            System.out.println("Cập nhật thành công. Số sinh viên đã được cập nhật: " + updatedRows);
        } catch (ValidationException e) {
            System.out.println("Cập nhật chuyên ngành thất bại: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        try {
            int studentId = ScannerUtils.readInt(scanner, "Nhập student_id cần xóa: ");
            studentController.deleteStudentById(studentId);
            System.out.println("Xóa sinh viên thành công.");
        } catch (ValidationException e) {
            System.out.println("Xóa sinh viên thất bại: " + e.getMessage());
        }
    }

    private void findStudentsByMajorName() {
        try {
            String majorName = ScannerUtils.readNonEmpty(scanner, "Nhập tên chuyên ngành: ");
            List<Student> students = studentController.findStudentsByMajorName(majorName);
            if (students.isEmpty()) {
                System.out.println("Không tìm thấy sinh viên thuộc chuyên ngành: " + majorName);
                return;
            }

            System.out.println("\nKết quả tìm kiếm:");
            System.out.printf("%-8s %-25s %-30s %-12s %-20s%n", "ID", "Họ tên", "Email", "Ngày sinh", "Chuyên ngành");
            for (Student student : students) {
                String dateOfBirth = student.getDateOfBirth() == null ? "N/A" : student.getDateOfBirth().toString();
                String major = student.getMajorName() == null ? "Chưa có" : student.getMajorName();
                System.out.printf("%-8d %-25s %-30s %-12s %-20s%n",
                        student.getStudentId(),
                        student.getFullName(),
                        student.getEmail(),
                        dateOfBirth,
                        major);
            }
        } catch (ValidationException e) {
            System.out.println("Tìm kiếm thất bại: " + e.getMessage());
        }
    }

    private void validatePasswordFlow() {
        try {
            String password = ScannerUtils.readNonEmpty(scanner, "Nhập password cần kiểm tra: ");
            studentController.validatePassword(password);
            System.out.println("Password hợp lệ.");
        } catch (ValidationException e) {
            System.out.println("Password không hợp lệ: " + e.getMessage());
        }
    }
}

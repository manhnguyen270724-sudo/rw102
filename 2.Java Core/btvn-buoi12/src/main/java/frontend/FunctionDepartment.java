package frontend;

import backend.IQLDepartment;
import backend.controller.DepartmentController;
import backend.controller.IDepartmentController;
import entity.Department;
import entity.ImportResult;
import utils.ScannerUtils;

import java.util.List;
import java.util.Scanner;

public class FunctionDepartment implements IQLDepartment {

    private final Scanner sc;
    private final IDepartmentController departmentController;

    public FunctionDepartment(Scanner sc) {
        this.sc = sc;
        this.departmentController = new DepartmentController();
    }

    public FunctionDepartment(Scanner sc, IDepartmentController departmentController) {
        this.sc = sc;
        this.departmentController = departmentController;
    }

    // Helper: in bảng Department
    public void inBangDepartment(List<Department> list) {
        if (list == null || list.isEmpty()) {
            System.out.println("Không có phòng ban nào.");
            return;
        }

        System.out.println("+--------+------------------------------------------+");
        System.out.printf("|%8s|%42s|\n", "ID", "Tên phòng ban");
        System.out.println("+--------+------------------------------------------+");

        for (Department dept : list) {
            System.out.printf("|%8d|%42s|\n", dept.getDepartmentId(), dept.getDepartmentName());
        }

        System.out.println("+--------+------------------------------------------+");
    }

    // 1. Hiển thị department
    @Override
    public void hienThiDepartment() {
        System.out.println("==== HIỂN THỊ TOÀN BỘ PHÒNG BAN ====");
        try {
            List<Department> list = departmentController.getListDepartments();
            inBangDepartment(list);
        } catch (Exception e) {
            System.err.println("Lỗi hiển thị phòng ban: " + e.getMessage());
        }
    }

    // 2. Tìm kiếm department theo tên
    @Override
    public void timKiemDepartmentTheoTen() {
        System.out.println("==== TÌM KIẾM PHÒNG BAN THEO TÊN ====");
        System.out.print("Nhập tên phòng ban cần tìm: ");
        String ten = sc.nextLine().trim();

        try {
            List<Department> list = departmentController.getDepartmentsByName(ten);
            if (list.isEmpty()) {
                System.out.println("Không tìm thấy phòng ban nào khớp với: " + ten);
            } else {
                inBangDepartment(list);
            }
        } catch (Exception e) {
            System.err.println("Lỗi tìm kiếm: " + e.getMessage());
        }
    }

    // 3. Thêm mới department
    @Override
    public void themMoiDepartment() {
        System.out.println("==== THÊM MỚI PHÒNG BAN ====");
        System.out.print("Nhập tên phòng ban: ");
        String ten = sc.nextLine().trim();

        try {
            boolean success = departmentController.createDepartment(ten);
            if (success) {
                System.out.println("Thêm mới phòng ban thành công!");
            } else {
                System.out.println("Thêm mới phòng ban thất bại!");
            }
        } catch (Exception e) {
            System.err.println("Lỗi thêm phòng ban: " + e.getMessage());
        }
    }

    // 4. Xóa department theo id
    @Override
    public void xoaDepartmentTheoId() {
        System.out.println("==== XÓA PHÒNG BAN THEO ID ====");
        System.out.print("Nhập ID phòng ban cần xóa: ");
        int id;
        try {
            id = ScannerUtils.inputInt(sc, "ID phải là số nguyên!");
        } catch (Exception e) {
            System.out.println("ID không hợp lệ!");
            return;
        }

        try {
            boolean success = departmentController.deleteDepartmentById(id);
            if (success) {
                System.out.println("Xóa phòng ban thành công!");
            } else {
                System.out.println("Không tìm thấy phòng ban có ID: " + id);
            }
        } catch (Exception e) {
            System.err.println("Lỗi xóa phòng ban (có thể do đang có nhân viên thuộc phòng ban này): " + e.getMessage());
        }
    }

    // 5. Update tên phòng ban theo id
    @Override
    public void updateTenPhongBanTheoId() {
        System.out.println("==== CẬP NHẬT TÊN PHÒNG BAN THEO ID ====");
        System.out.print("Nhập ID phòng ban cần cập nhật: ");
        int id;
        try {
            id = ScannerUtils.inputInt(sc, "ID phải là số nguyên!");
        } catch (Exception e) {
            System.out.println("ID không hợp lệ!");
            return;
        }

        System.out.print("Nhập tên mới của phòng ban: ");
        String tenMoi = sc.nextLine().trim();

        try {
            boolean success = departmentController.updateDepartmentName(id, tenMoi);
            if (success) {
                System.out.println("Cập nhật tên phòng ban thành công!");
            } else {
                System.out.println("Không tìm thấy phòng ban có ID: " + id);
            }
        } catch (Exception e) {
            System.err.println("Lỗi cập nhật phòng ban: " + e.getMessage());
        }
    }

    // Chức năng: Import Department từ file CSV
    @Override
    public void importDepartmentTuCSV() {
        System.out.println("\n==== IMPORT DEPARTMENT TỪ FILE CSV ====");
        System.out.print("Nhập đường dẫn file CSV (Nhấn Enter để dùng mặc định 'departments.csv'): ");
        String filePath = sc.nextLine().trim();
        if (filePath.isEmpty()) {
            filePath = "departments.csv";
        }

        System.out.println("-> Đang kiểm tra và import dữ liệu từ file: " + filePath + "...");
        try {
            int count = departmentController.importDepartmentsFromCSV(filePath);
            System.out.println("\n===> IMPORT THÀNH CÔNG " + count + " PHÒNG BAN VÀO CƠ SỞ DỮ LIỆU!");
            System.out.println("\nDanh sách phòng ban sau khi import:");
            hienThiDepartment();
        } catch (Exception e) {
            System.err.println("\n===> IMPORT DEPARTMENT THẤT BẠI: " + e.getMessage());
        }
    }

    // Chức năng Buổi 12: Import Department theo dạng Generic
    @Override
    public void importDepartmentTuCSVGeneric() {
        System.out.println("\n==== IMPORT DEPARTMENT THEO DẠNG GENERIC (BUỔI 12) ====");
        System.out.print("Nhập đường dẫn file CSV (Nhấn Enter để dùng mặc định 'departments.csv'): ");
        String filePath = sc.nextLine().trim();
        if (filePath.isEmpty()) {
            filePath = "departments.csv";
        }

        System.out.println("-> Đang kiểm tra và import dữ liệu theo Generic Csv Importer từ file: " + filePath + "...");
        try {
            ImportResult result = departmentController.importDepartmentsFromCSVGeneric(filePath);
            System.out.println("\n================ KẾT QUẢ IMPORT DEPARTMENT (GENERIC) ================");
            System.out.println("-> Tổng số bản ghi trong file : " + result.getTotalRows());
            System.out.println("-> Import thành công          : " + result.getSuccessCount() + " phòng ban");
            System.out.println("-> Số bản ghi bị lỗi          : " + result.getErrorCount());

            if (result.hasErrors()) {
                System.out.println("\n[!] CẢNH BÁO: Phát hiện " + result.getErrorCount() + " bản ghi bị lỗi!");
                System.out.println("-> Đã xuất danh sách các dòng lỗi ra file: " + result.getErrorFilePath());
                System.out.println("\nChi tiết lỗi từng dòng:");
                for (String err : result.getErrorMessages()) {
                    System.out.println("   [x] " + err);
                }
            }

            if (result.getSuccessCount() > 0) {
                System.out.println("\n===> ĐÃ IMPORT THÀNH CÔNG " + result.getSuccessCount() + " PHÒNG BAN VÀO CƠ SỞ DỮ LIỆU!");
                System.out.println("\nDanh sách phòng ban sau khi import:");
                hienThiDepartment();
            } else {
                System.err.println("\n===> KHÔNG CÓ BẢN GHI NÀO ĐƯỢC IMPORT VÀO CƠ SỞ DỮ LIỆU!");
            }
        } catch (Exception e) {
            System.err.println("\n===> IMPORT DEPARTMENT GENERIC THẤT BẠI: " + e.getMessage());
        }
    }
}

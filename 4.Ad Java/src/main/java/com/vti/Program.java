package com.vti;

import com.vti.entity.Account;
import com.vti.entity.Department;
import com.vti.entity.Group;
import com.vti.entity.GroupAccount;
import com.vti.repository.AccountRepository;
import com.vti.repository.DepartmentRepository;
import com.vti.repository.GroupAccountRepository;
import com.vti.repository.GroupRepository;
import com.vti.utils.HibernateUtils;

import java.util.Date;
import java.util.List;

public class Program {

    public static void main(String[] args) {
        DepartmentRepository departmentRepo = new DepartmentRepository();
        AccountRepository accountRepo = new AccountRepository();
        GroupRepository groupRepo = new GroupRepository();
        GroupAccountRepository groupAccountRepo = new GroupAccountRepository();

        // ================= 1. CRUD DEPARTMENT =================
        System.out.println("=== 1. TEST DEPARTMENT ===");
        Department newDept = new Department("DevOps");
        departmentRepo.createDepartment(newDept);
        System.out.println("Đã thêm: " + newDept);

        newDept.setName("DevOps Team");
        departmentRepo.updateDepartment(newDept);
        System.out.println("Sau khi sửa: " + departmentRepo.getDepartmentById(newDept.getId()));

        List<Department> departments = departmentRepo.getAllDepartments();
        departments.forEach(System.out::println);

        // ================= 2. CRUD ACCOUNT =================
        System.out.println("\n=== 2. TEST ACCOUNT ===");
        Account newAcc = new Account("dung.pham@vti.com", "dung.pham", "Pham Van Dung", newDept);
        accountRepo.createAccount(newAcc);
        System.out.println("Đã thêm: " + newAcc);

        newAcc.setFullName("Pham Van Dung (Updated)");
        accountRepo.updateAccount(newAcc);
        System.out.println("Sau khi sửa: " + accountRepo.getAccountById(newAcc.getId()));

        List<Account> accounts = accountRepo.getAllAccounts();
        accounts.forEach(System.out::println);

        // ================= 3. CRUD GROUP =================
        System.out.println("\n=== 3. TEST GROUP ===");
        Group newGroup = new Group("Hibernate Class", newAcc);
        groupRepo.createGroup(newGroup);
        System.out.println("Đã thêm: " + newGroup);

        newGroup.setName("Hibernate Class K1");
        groupRepo.updateGroup(newGroup);
        System.out.println("Sau khi sửa: " + groupRepo.getGroupById(newGroup.getId()));

        List<Group> groups = groupRepo.getAllGroups();
        groups.forEach(System.out::println);

        // ================= 4. CRUD GROUP_ACCOUNT =================
        System.out.println("\n=== 4. TEST GROUP_ACCOUNT ===");
        GroupAccount newGA = new GroupAccount(newGroup, newAcc);
        groupAccountRepo.createGroupAccount(newGA);
        System.out.println("Đã thêm: " + newGA);

        newGA.setJoinDate(new Date());
        groupAccountRepo.updateGroupAccount(newGA);
        System.out.println("Sau khi sửa: " + groupAccountRepo.getGroupAccountById(newGroup.getId(), newAcc.getId()));

        List<GroupAccount> groupAccounts = groupAccountRepo.getAllGroupAccounts();
        groupAccounts.forEach(System.out::println);

        // ================= 5. TEST DELETE (Xóa theo thứ tự để không lỗi khóa ngoại) =================
        System.out.println("\n=== 5. TEST DELETE ===");
        groupAccountRepo.deleteGroupAccount(newGroup.getId(), newAcc.getId());
        groupRepo.deleteGroup(newGroup.getId());
        accountRepo.deleteAccount(newAcc.getId());
        departmentRepo.deleteDepartment(newDept.getId());
        System.out.println("Đã xóa các dữ liệu test thành công!");

        // Đóng SessionFactory khi kết thúc chương trình
        HibernateUtils.getInstance().closeFactory();
    }
}

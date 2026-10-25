package backend.service;

import entity.Department;
import entity.ImportResult;

import java.sql.SQLException;
import java.util.List;

public interface IDepartmentService {
    List<Department> getListDepartments() throws SQLException;

    List<Department> getDepartmentsByName(String name) throws SQLException;

    Department getDepartmentById(int id) throws SQLException;

    boolean isDepartmentExistsById(int id) throws SQLException;

    boolean isDepartmentExistsByName(String name) throws SQLException;

    boolean createDepartment(String departmentName) throws Exception;

    boolean deleteDepartmentById(int id) throws Exception;

    boolean updateDepartmentName(int id, String newName) throws Exception;

    int importDepartmentsFromCSV(String filePath) throws Exception;

    ImportResult importDepartmentsFromCSVGeneric(String filePath) throws Exception;
}

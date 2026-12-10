package com.vti.testing_system.service.impl;

import com.vti.testing_system.entity.Department;
import com.vti.testing_system.repository.IDepartmentRepository;
import com.vti.testing_system.service.IDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements IDepartmentService {

    @Autowired
    private IDepartmentRepository departmentRepository;

    @Override
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Override
    public Department findById(Integer id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department ID không tồn tại!"));
    }

    @Override
    public List<Department> findByName(String name) {
        return departmentRepository.findByNameContains(name);
    }

    @Override
    public void deleteById(Integer id) {
        departmentRepository.deleteById(id);
    }

    @Override
    public void create(Department department) {
        departmentRepository.save(department);// tạo mới
    }

    @Override
    public void update(Integer id, Department departmentUpdate) {
        // kiểm tra xem department có id đưa vào có ton tại ko?
        if (departmentRepository.existsById(id)) {
            // tìm department
            Department department = departmentRepository.findById(id).get();

            // setName cho department đó
            department.setName(departmentUpdate.getName());

            // lưu lại
            departmentRepository.save(department);// update
        } else {
            throw new RuntimeException("ID ko tồn tại!");
        }
    }
}

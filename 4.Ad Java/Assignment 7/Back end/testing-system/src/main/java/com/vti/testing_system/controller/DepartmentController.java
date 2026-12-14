package com.vti.testing_system.controller;

import com.vti.testing_system.entity.Department;
import com.vti.testing_system.service.IDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")// cho các domain khác call API tới
@RequestMapping("api/v1/departments")
public class DepartmentController {

    @Autowired
    private IDepartmentService departmentService; // = new DepartmentServiceImpl()

    // lay ra toàn bộ department
    @GetMapping
    public List<Department> findAll() {
        return departmentService.findAll();
    }

    // tìm kiem theo id   do id là khóa chính nên chỉ trả về 1 department
    @GetMapping({"/{id}", "/{id}/find"})//   localhost:8082/api/v1/departments/1
    public Department findById(@PathVariable(name = "id") Integer id) {
        return departmentService.findById(id);
    }

    // tìm kiem gần đúng theo ten phong ban    -> có thể trả ra nhiều kết quả nên -> list
    @GetMapping("/search")//    localhost:8080/api/v1/departments/search?name=sa
    public List<Department> findByName(@RequestParam(name = "name") String name) {
        return departmentService.findByName(name);
    }

    // xóa theo id
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable(name = "id") Integer id) {
        departmentService.deleteById(id);
    }

    // tạo department
    @PostMapping
    public void create(@RequestBody Department department) {
        departmentService.create(department);
    }

    // update thông tin(name) department theo id
    @PutMapping("/{id}")
    public void update(@PathVariable Integer id
            , @RequestBody Department departmentUpdate) {
        departmentService.update(id, departmentUpdate);
    }
}

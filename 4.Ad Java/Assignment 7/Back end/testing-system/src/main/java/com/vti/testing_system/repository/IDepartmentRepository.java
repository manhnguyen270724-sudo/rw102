package com.vti.testing_system.repository;

import com.vti.testing_system.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IDepartmentRepository extends JpaRepository<Department, Integer> {

    List<Department> findByNameContains(String name);

    List<Department> id(Integer id);
}

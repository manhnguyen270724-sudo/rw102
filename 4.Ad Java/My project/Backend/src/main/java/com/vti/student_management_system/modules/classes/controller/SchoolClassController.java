package com.vti.student_management_system.modules.classes.controller;

import com.vti.student_management_system.modules.classes.dto.ClassDtos.*;
import com.vti.student_management_system.modules.classes.service.SchoolClassService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassService classService;

    @GetMapping
    public Page<ClassResponse> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String academicYear,
            @PageableDefault(size = 10, sort = "classId", direction = Sort.Direction.DESC) Pageable pageable) {
        return classService.search(keyword, academicYear, pageable);
    }

    @GetMapping("/all")
    public List<ClassResponse> findAll() {
        return classService.findAll();
    }

    @GetMapping("/academic-years")
    public List<String> getAcademicYears() {
        return classService.getAcademicYears();
    }

    @GetMapping("/departments")
    public List<String> getDepartments() {
        return classService.getDepartments();
    }

    @GetMapping("/{id}")
    public ClassResponse getById(@PathVariable Integer id) {
        return classService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClassResponse create(@Valid @RequestBody ClassRequest request) {
        return classService.create(request);
    }

    @PutMapping("/{id}")
    public ClassResponse update(@PathVariable Integer id, @Valid @RequestBody ClassRequest request) {
        return classService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        classService.delete(id);
    }
}

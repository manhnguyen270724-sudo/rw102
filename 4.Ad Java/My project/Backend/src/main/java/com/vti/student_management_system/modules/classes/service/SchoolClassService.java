package com.vti.student_management_system.modules.classes.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.modules.classes.dto.ClassDtos.*;
import com.vti.student_management_system.modules.classes.entity.SchoolClass;
import com.vti.student_management_system.modules.classes.repository.SchoolClassRepository;
import com.vti.student_management_system.modules.students.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolClassService {

    private final SchoolClassRepository classRepository;
    private final StudentRepository studentRepository;

    public Page<ClassResponse> search(String keyword, String academicYear, Pageable pageable) {
        return classRepository.search(keyword, academicYear, pageable).map(this::toDto);
    }

    public List<ClassResponse> findAll() {
        return classRepository.findAll(Sort.by(Sort.Direction.ASC, "className"))
                .stream()
                .map(this::toDto)
                .toList();
    }

    public List<String> getAcademicYears() {
        return classRepository.findDistinctAcademicYears();
    }

    public List<String> getDepartments() {
        return classRepository.findDistinctDepartments();
    }

    public ClassResponse getById(Integer id) {
        return toDto(findById(id));
    }

    @Transactional
    public ClassResponse create(ClassRequest req) {
        String name = req.className().trim();
        if (classRepository.existsByClassName(name)) {
            throw new BadRequestException("Tên lớp đã tồn tại: " + name);
        }
        SchoolClass entity = SchoolClass.builder()
                .className(name)
                .department(req.department().trim())
                .academicYear(req.academicYear().trim())
                .build();
        return toDto(classRepository.save(entity));
    }

    @Transactional
    public ClassResponse update(Integer id, ClassRequest req) {
        SchoolClass entity = findById(id);
        String name = req.className().trim();
        if (classRepository.existsByClassNameAndClassIdNot(name, id)) {
            throw new BadRequestException("Tên lớp đã tồn tại: " + name);
        }
        entity.setClassName(name);
        entity.setDepartment(req.department().trim());
        entity.setAcademicYear(req.academicYear().trim());
        return toDto(classRepository.save(entity));
    }

    @Transactional
    public void delete(Integer id) {
        SchoolClass entity = findById(id);
        long count = studentRepository.countBySchoolClassClassId(id);
        if (count > 0) {
            throw new BadRequestException("Không thể xóa lớp đang có " + count + " sinh viên.");
        }
        classRepository.delete(entity);
    }

    private SchoolClass findById(Integer id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học với ID: " + id));
    }

    private ClassResponse toDto(SchoolClass c) {
        return new ClassResponse(
                c.getClassId(),
                c.getClassName(),
                c.getDepartment(),
                c.getAcademicYear(),
                studentRepository.countBySchoolClassClassId(c.getClassId())
        );
    }
}

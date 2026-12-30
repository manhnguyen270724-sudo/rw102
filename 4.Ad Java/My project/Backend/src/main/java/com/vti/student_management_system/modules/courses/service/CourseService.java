package com.vti.student_management_system.modules.courses.service;

import com.vti.student_management_system.common.exception.BadRequestException;
import com.vti.student_management_system.common.exception.ResourceNotFoundException;
import com.vti.student_management_system.modules.courses.dto.CourseDtos.*;
import com.vti.student_management_system.modules.courses.entity.Course;
import com.vti.student_management_system.modules.courses.repository.CourseRepository;
import com.vti.student_management_system.modules.scores.repository.ScoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final ScoreRepository scoreRepository;

    public Page<CourseResponse> search(String keyword, Integer credits, Pageable pageable) {
        return courseRepository.search(keyword, credits, pageable).map(this::toDto);
    }

    public List<CourseResponse> findAll() {
        return courseRepository.findAll(Sort.by(Sort.Direction.ASC, "courseCode"))
                .stream()
                .map(this::toDto)
                .toList();
    }

    public CourseResponse getById(Integer id) {
        return toDto(findById(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest req) {
        String code = req.courseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCode(code)) {
            throw new BadRequestException("Mã môn học đã tồn tại: " + code);
        }
        Course course = Course.builder()
                .courseCode(code)
                .courseName(req.courseName().trim())
                .credits(req.credits())
                .build();
        return toDto(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Integer id, CourseRequest req) {
        Course course = findById(id);
        String code = req.courseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeAndCourseIdNot(code, id)) {
            throw new BadRequestException("Mã môn học đã tồn tại: " + code);
        }
        course.setCourseCode(code);
        course.setCourseName(req.courseName().trim());
        course.setCredits(req.credits());
        return toDto(courseRepository.save(course));
    }

    @Transactional
    public void delete(Integer id) {
        Course course = findById(id);
        scoreRepository.deleteByCourseCourseId(id);
        courseRepository.delete(course);
    }

    private Course findById(Integer id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học với ID: " + id));
    }

    private CourseResponse toDto(Course c) {
        return new CourseResponse(c.getCourseId(), c.getCourseCode(), c.getCourseName(), c.getCredits());
    }
}

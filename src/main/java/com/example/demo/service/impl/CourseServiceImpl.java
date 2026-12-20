
package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;
import com.example.demo.service.CourseService;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    @Override
    public Page<Course> getCourses(String keyword, int page, int size) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("id").ascending());

        if (keyword == null || keyword.isBlank()) {
            return courseRepository.findAll(pageable);
        }

        return courseRepository.search(keyword.trim(), pageable);
    }

    @Override
    public Optional<Course> getCourseById(Long id) {
        return courseRepository.findById(id);
    }

    @Override
    public Course saveCourse(Course course) {

        course.setCourseCode(course.getCourseCode().trim());
        course.setName(course.getName().trim());

        if (course.getId() == null) {

            if (courseRepository.existsByCourseCodeIgnoreCase(
                    course.getCourseCode())) {
                throw new IllegalArgumentException(
                        "Course code already exists");
            }

            if (courseRepository.existsByNameIgnoreCase(
                    course.getName())) {
                throw new IllegalArgumentException(
                        "Course name already exists");
            }

        } else {

            if (courseRepository.existsByCourseCodeIgnoreCaseAndIdNot(
                    course.getCourseCode(), course.getId())) {
                throw new IllegalArgumentException(
                        "Course code already exists");
            }

            if (courseRepository.existsByNameIgnoreCaseAndIdNot(
                    course.getName(), course.getId())) {
                throw new IllegalArgumentException(
                        "Course name already exists");
            }
        }

        return courseRepository.save(course);
    }

    @Override
    public void deleteCourseById(Long id) {

        if (!courseRepository.existsById(id)) {
            throw new IllegalArgumentException("Course not found");
        }

        courseRepository.deleteById(id);
    }
}

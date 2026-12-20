
package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

import com.example.demo.model.Course;

public interface CourseService {

    List<Course> getAllCourses();

    Optional<Course> getCourseById(Long id);

    Page<Course> getCourses(String keyword, int page, int size);
    
    Course saveCourse(Course course);

    void deleteCourseById(Long id);
}
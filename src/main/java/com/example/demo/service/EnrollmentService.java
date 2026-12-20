
package com.example.demo.service;

import java.util.List;

import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;

public interface EnrollmentService {

    List<Course> getCoursesByStudentId(Long studentId);

    List<Enrollment> getEnrollmentsByStudentId(Long studentId);

    List<Enrollment> getAllEnrollments();

    Enrollment enrollStudent(Long studentId, Long courseId);

    void deleteEnrollment(Long id);
}

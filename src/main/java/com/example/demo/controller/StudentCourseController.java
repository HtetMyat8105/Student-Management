
package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.AppUser;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;

@Controller
@RequestMapping("/student/courses")
@PreAuthorize("hasRole('STUDENT')")
public class StudentCourseController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public StudentCourseController(
            UserRepository userRepository,
            StudentRepository studentRepository,
            CourseService courseService,
            EnrollmentService enrollmentService) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    // Available courses
    @GetMapping("/available")
    public String availableCourses(
            Authentication authentication,
            Model model) {

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        if (user.getEmail() == null || user.getEmail().isBlank()) {

            model.addAttribute("profileNotFound", true);
            return "student/available-courses";
        }

        var student = studentRepository
                .findByEmailIgnoreCase(user.getEmail());

        if (student.isEmpty()) {

            model.addAttribute("profileNotFound", true);
            return "student/available-courses";
        }

        var enrolledCourses =
                enrollmentService.getCoursesByStudentId(
                        student.get().getId());

        var enrolledCourseIds = enrolledCourses.stream()
                .map(course -> course.getId())
                .toList();

        model.addAttribute("profileNotFound", false);
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("enrollments", enrolledCourses);
        model.addAttribute("enrolledCourseIds", enrolledCourseIds);

        return "student/available-courses";
    }

    // My courses with enrollment date and status
    @GetMapping("/my-courses")
    public String myCourses(
            Authentication authentication,
            Model model) {

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        if (user.getEmail() == null || user.getEmail().isBlank()) {

            model.addAttribute("profileNotFound", true);
            model.addAttribute("enrollments", java.util.List.of());

            return "student/courses";
        }

        var student = studentRepository
                .findByEmailIgnoreCase(user.getEmail());

        if (student.isEmpty()) {

            model.addAttribute("profileNotFound", true);
            model.addAttribute("enrollments", java.util.List.of());

            return "student/courses";
        }

        var enrollments =
                enrollmentService.getEnrollmentsByStudentId(
                        student.get().getId());

        model.addAttribute("profileNotFound", false);
        model.addAttribute("enrollments", enrollments);

        return "student/courses";
    }

    // Enroll course
    @PostMapping("/enroll")
    public String enroll(
            Authentication authentication,
            @RequestParam Long courseId,
            RedirectAttributes ra) {

        var user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        var student = studentRepository
                .findByEmailIgnoreCase(user.getEmail());

        if (student.isEmpty()) {

            ra.addFlashAttribute("error",
                    "Student profile not found. Contact Admin.");

            return "redirect:/student/courses/available";
        }

        try {

            enrollmentService.enrollStudent(
                    student.get().getId(), courseId);

            ra.addFlashAttribute("message",
                    "Course enrolled successfully!");

        } catch (IllegalArgumentException e) {

            ra.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/student/courses/available";
    }
}


package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.CourseService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.repository.StudentRepository;

@Controller
@RequestMapping("/enrollments")
@PreAuthorize("hasRole('ADMIN')")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentRepository studentRepository;
    private final CourseService courseService;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            StudentRepository studentRepository,
            CourseService courseService) {

        this.enrollmentService = enrollmentService;
        this.studentRepository = studentRepository;
        this.courseService = courseService;
    }

    @GetMapping
    public String list(Model model) {

        model.addAttribute(
                "enrollments",
                enrollmentService.getAllEnrollments());

        return "enrollments/index";
    }

    @GetMapping("/new")
    public String newForm(Model model) {

        model.addAttribute("students",
                studentRepository.findAll());

        model.addAttribute("courses",
                courseService.getAllCourses());

        return "enrollments/form";
    }

    @PostMapping
    public String enroll(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            RedirectAttributes ra) {

        try {

            enrollmentService.enrollStudent(
                    studentId, courseId);

            ra.addFlashAttribute(
                    "message",
                    "Student enrolled successfully");

        } catch (IllegalArgumentException e) {

            ra.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/enrollments";
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes ra) {

        try {

            enrollmentService.deleteEnrollment(id);

            ra.addFlashAttribute(
                    "message",
                    "Enrollment deleted successfully");

        } catch (IllegalArgumentException e) {		

            ra.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/enrollments";
    }
}
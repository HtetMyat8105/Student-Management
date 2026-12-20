
package com.example.demo.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.AppUser;
import com.example.demo.model.Course;
import com.example.demo.model.Role;
import com.example.demo.model.Teacher;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.UserRepository;

@Controller
@RequestMapping("/teacher/profile")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherProfileController {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public TeacherProfileController(
            TeacherRepository teacherRepository,
            UserRepository userRepository,
            CourseRepository courseRepository) {

        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    // 1. View Teacher Profile
    @GetMapping
    public String viewProfile(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Course> courses =
                courseRepository.findByTeacherId(teacher.getId());

        model.addAttribute("teacher", teacher);
        model.addAttribute("user", teacher.getUser());
        model.addAttribute("courses", courses);

        return "teacher/profile";
    }

    // 2. Update Teacher Profile
    @PostMapping("/update")
    public String updateProfile(
            Authentication authentication,
            @RequestParam String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String specialization,
            RedirectAttributes redirectAttributes) {

        try {

            Teacher teacher = getLoggedInTeacher(authentication);

            // Validate Teacher Name
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Teacher name is required.");
            }

            if (name.trim().length() > 100) {
                throw new IllegalArgumentException(
                        "Teacher name must not exceed 100 characters.");
            }

            if (phone != null && phone.length() > 20) {
                throw new IllegalArgumentException(
                        "Phone must not exceed 20 characters.");
            }

            if (specialization != null
                    && specialization.length() > 100) {
                throw new IllegalArgumentException(
                        "Specialization must not exceed 100 characters.");
            }

            teacher.setName(name.trim());
            teacher.setPhone(
                    phone == null || phone.isBlank()
                            ? null : phone.trim());

            teacher.setSpecialization(
                    specialization == null
                            || specialization.isBlank()
                            ? null : specialization.trim());

            teacherRepository.save(teacher);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Profile updated successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/teacher/profile";
    }

    // 3. Get Logged-in Teacher
    private Teacher getLoggedInTeacher(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new IllegalArgumentException(
                    "Please login first.");
        }

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account not found."));

        if (user.getRole() != Role.TEACHER) {
            throw new IllegalArgumentException(
                    "Teacher account required.");
        }

        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Teacher profile not found."));
    }
}

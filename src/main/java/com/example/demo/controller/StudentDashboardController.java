
package com.example.demo.controller;

import java.util.Optional;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.AppUser;
import com.example.demo.model.Student;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.StudentRepository;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentDashboardController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;

    public StudentDashboardController(
            UserRepository userRepository,
            StudentRepository studentRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        Optional<AppUser> account =
                userRepository.findByUsername(authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();

        model.addAttribute("account", user);

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            model.addAttribute("profileNotFound", true);
            return "student/dashboard";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(user.getEmail());

        if (profile.isPresent()) {
            model.addAttribute("profile", profile.get());
        } else {
            model.addAttribute("profileNotFound", true);
        }

        return "student/dashboard";
    }
}
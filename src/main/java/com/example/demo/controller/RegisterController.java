
package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.RegisterForm;
import com.example.demo.service.CourseService;
import com.example.demo.service.RegistrationService;

import jakarta.validation.Valid;

@Controller
public class RegisterController {

    private final RegistrationService registrationService;
    private final CourseService courseService;

    public RegisterController(
            RegistrationService registrationService,
            CourseService courseService) {

        this.registrationService = registrationService;
        this.courseService = courseService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {

        model.addAttribute("registerForm", new RegisterForm());

        loadCourses(model);

        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (form.getPassword() == null
                || !form.getPassword().equals(form.getConfirmPassword())) {

            result.rejectValue(
                    "confirmPassword",
                    "password.mismatch",
                    "Passwords do not match");
        }

        if (result.hasErrors()) {
            loadCourses(model);
            return "register";
        }

        try {

            registrationService.register(form);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Registration successful. You can now login.");

            return "redirect:/login";

        } catch (IllegalArgumentException ex) {

            model.addAttribute("registerError", ex.getMessage());

            loadCourses(model);

            return "register";
        }
    }

    private void loadCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
    }
}

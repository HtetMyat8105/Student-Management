
package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Exam;
import com.example.demo.service.CourseService;
import com.example.demo.service.ExamService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/exams")
@PreAuthorize("hasRole('ADMIN')")
public class ExamController {

    private final ExamService examService;
    private final CourseService courseService;

    public ExamController(
            ExamService examService,
            CourseService courseService) {
        this.examService = examService;
        this.courseService = courseService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("exams", examService.getAllExams());
        return "admin/exams/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("exam", new Exam());
        model.addAttribute("courses", courseService.getAllCourses());
        return "admin/exams/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("exam") Exam exam,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("courses", courseService.getAllCourses());
            return "admin/exams/form";
        }

        try {
            examService.saveExam(exam);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Exam saved successfully!");
            return "redirect:/admin/exams";

        } catch (IllegalArgumentException e) {
            model.addAttribute("courses", courseService.getAllCourses());
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/exams/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return examService.getExamById(id)
                .map(exam -> {
                    model.addAttribute("exam", exam);
                    model.addAttribute("courses", courseService.getAllCourses());
                    return "admin/exams/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Exam not found!");
                    return "redirect:/admin/exams";
                });
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            examService.deleteExam(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Exam deleted successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/exams";
    }
}

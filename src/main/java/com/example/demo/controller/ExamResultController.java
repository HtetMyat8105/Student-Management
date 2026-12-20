
package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.ExamResult;
import com.example.demo.service.ExamResultService;
import com.example.demo.service.ExamService;
import com.example.demo.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/exam-results")
@PreAuthorize("hasRole('ADMIN')")
public class ExamResultController {

    private final ExamResultService resultService;
    private final ExamService examService;
    private final StudentService studentService;

    public ExamResultController(
            ExamResultService resultService,
            ExamService examService,
            StudentService studentService) {
        this.resultService = resultService;
        this.examService = examService;
        this.studentService = studentService;
    }

    @GetMapping
    public String index(Model model) {
    	model.addAttribute("active", "exam-results");
        model.addAttribute("results", resultService.getAllResults());
        return "admin/exam-results/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("result", new ExamResult());
        loadFormData(model);
        return "admin/exam-results/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("result") ExamResult result,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            loadFormData(model);
            return "admin/exam-results/form";
        }

        try {
            resultService.saveResult(result);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Exam result saved successfully!");

            return "redirect:/admin/exam-results";

        } catch (IllegalArgumentException e) {
            loadFormData(model);
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/exam-results/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return resultService.getResultById(id)
                .map(result -> {
                    model.addAttribute("result", result);
                    loadFormData(model);
                    return "admin/exam-results/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Result not found!");
                    return "redirect:/admin/exam-results";
                });
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            resultService.deleteResult(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Exam result deleted successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/exam-results";
    }

    private void loadFormData(Model model) {
        model.addAttribute("exams", examService.getAllExams());
        model.addAttribute(
                "students",
                studentService.getStudents("", 0, 100));
    }
}

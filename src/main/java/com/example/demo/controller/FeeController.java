
package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Fee;
import com.example.demo.service.FeeService;
import com.example.demo.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/fees")
@PreAuthorize("hasRole('ADMIN')")
public class FeeController {

    private final FeeService feeService;
    private final StudentService studentService;

    public FeeController(
            FeeService feeService,
            StudentService studentService) {
        this.feeService = feeService;
        this.studentService = studentService;
    }

    @GetMapping
    public String index(Model model) {
    	model.addAttribute("active", "fees");	
        model.addAttribute("fees", feeService.getAllFees());
        return "admin/fees/index";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("fee", new Fee());
        loadFormData(model);
        return "admin/fees/form";
    }

    @PostMapping("/save")
    public String save(
            @Valid @ModelAttribute("fee") Fee fee,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            loadFormData(model);
            return "admin/fees/form";
        }

        try {
            feeService.saveFee(fee);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Fee saved successfully!");

            return "redirect:/admin/fees";

        } catch (IllegalArgumentException e) {
            loadFormData(model);
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/fees/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        return feeService.getFeeById(id)
                .map(fee -> {
                    model.addAttribute("fee", fee);
                    loadFormData(model);
                    return "admin/fees/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage", "Fee not found!");
                    return "redirect:/admin/fees";
                });
    }

    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            feeService.deleteFee(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Fee deleted successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/fees";
    }

    private void loadFormData(Model model) {
        model.addAttribute(
                "students",
                studentService.getStudents("", 0, 100));
    }
}

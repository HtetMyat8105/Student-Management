
package com.example.demo.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.TeacherForm;
import com.example.demo.service.TeacherService;
import com.example.demo.dto.TeacherEditForm;
import com.example.demo.model.Teacher;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/teachers")
@PreAuthorize("hasRole('ADMIN')")
public class TeacherController {

    private final TeacherService teacherService;

    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String listTeachers(Model model) {
        model.addAttribute("teachers", teacherService.getAllTeachers());
        return "admin/teachers/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("teacherForm", new TeacherForm());
        return "admin/teachers/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Teacher teacher = teacherService.getTeacherById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found."));

        TeacherEditForm form = new TeacherEditForm();
        form.setName(teacher.getName());
        form.setPhone(teacher.getPhone());
        form.setSpecialization(teacher.getSpecialization());

        model.addAttribute("teacherForm", form);
        model.addAttribute("teacherId", id);

        return "admin/teachers/edit";
    }

    @PostMapping("/update/{id}")
    public String updateTeacher(
            @PathVariable Long id,
            @Valid @ModelAttribute("teacherForm") TeacherEditForm form,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("teacherId", id);
            return "admin/teachers/edit";
        }

        try {
            teacherService.updateTeacher(id, form);

            redirectAttributes.addFlashAttribute(
                    "successMessage", "Teacher updated successfully!");

            return "redirect:/admin/teachers";

        } catch (IllegalArgumentException e) {
            model.addAttribute("teacherId", id);
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/teachers/edit";
        }
    }
    
    @PostMapping("/save")
    public String saveTeacher(
            @Valid @ModelAttribute("teacherForm") TeacherForm form,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "admin/teachers/form";
        }

        try {
            teacherService.createTeacher(form);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Teacher created successfully!");
            return "redirect:/admin/teachers";

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "admin/teachers/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteTeacher(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            teacherService.deleteTeacher(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Teacher deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "Unable to delete teacher.");
        }

        return "redirect:/admin/teachers";
    }
}

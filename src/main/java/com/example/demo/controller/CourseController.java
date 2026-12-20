
package com.example.demo.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.Course;
import com.example.demo.model.Teacher;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.service.CourseService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/courses")
@PreAuthorize("hasRole('ADMIN')")
public class CourseController {

    private final CourseService courseService;
    private final TeacherRepository teacherRepository;

    public CourseController(
            CourseService courseService,
            TeacherRepository teacherRepository) {

        this.courseService = courseService;
        this.teacherRepository = teacherRepository;
    }

    @InitBinder("course")
    public void initBinder(WebDataBinder binder) {
        binder.setDisallowedFields("id", "teacher");
    }

    // Load teachers for Course Form
    @ModelAttribute("teachers")
    public List<Teacher> getTeachers() {
        return teacherRepository.findAll();
    }

    // Display courses with search and pagination
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        int size = 5;

        Page<Course> coursePage =
                courseService.getCourses(keyword, page, size);

        model.addAttribute("coursePage", coursePage);
        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursePage.getTotalPages());

        return "courses/index";
    }

    // Show new Course form
    @GetMapping("/new")
    public String newForm(Model model) {

        model.addAttribute("course", new Course());

        return "courses/form";
    }

    // Save new Course
    @PostMapping
    public String save(
            @Valid @ModelAttribute("course") Course course,
            BindingResult result,
            @RequestParam(required = false) Long teacherId,
            Model model,
            RedirectAttributes ra) {

        if (result.hasErrors()) {
            return "courses/form";
        }

        try {

            assignTeacher(course, teacherId);

            courseService.saveCourse(course);

            ra.addFlashAttribute(
                    "message",
                    "Course added successfully");

            return "redirect:/courses";

        } catch (IllegalArgumentException e) {

            model.addAttribute("courseError", e.getMessage());

            return "courses/form";
        }
    }

    // Show Edit Course form
    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable Long id,
            Model model,
            RedirectAttributes ra) {

        return courseService.getCourseById(id)
                .map(course -> {

                    model.addAttribute("course", course);

                    return "courses/form";
                })
                .orElseGet(() -> {

                    ra.addFlashAttribute(
                            "error",
                            "Course not found");

                    return "redirect:/courses";
                });
    }

    // Update Course
    @PostMapping("/edit/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("course") Course course,
            BindingResult result,
            @RequestParam(required = false) Long teacherId,
            Model model,
            RedirectAttributes ra) {

        if (courseService.getCourseById(id).isEmpty()) {

            ra.addFlashAttribute(
                    "error",
                    "Course not found");

            return "redirect:/courses";
        }

        course.setId(id);

        if (result.hasErrors()) {
            return "courses/form";
        }

        try {

            assignTeacher(course, teacherId);

            courseService.saveCourse(course);

            ra.addFlashAttribute(
                    "message",
                    "Course updated successfully");

            return "redirect:/courses";

        } catch (IllegalArgumentException e) {

            model.addAttribute("courseError", e.getMessage());

            return "courses/form";
        }
    }

    // Assign Teacher to Course
    private void assignTeacher(Course course, Long teacherId) {

        if (teacherId == null) {

            course.setTeacher(null);

            return;
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Selected teacher not found."));

        course.setTeacher(teacher);
    }

    // Delete Course
    @PostMapping("/delete/{id}")
    public String delete(
            @PathVariable Long id,
            RedirectAttributes ra) {

        try {

            courseService.deleteCourseById(id);

            ra.addFlashAttribute(
                    "message",
                    "Course deleted successfully");

        } catch (IllegalArgumentException e) {

            ra.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/courses";
    }
}

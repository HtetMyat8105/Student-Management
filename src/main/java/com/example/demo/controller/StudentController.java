package com.example.demo.controller;

import java.util.List;

import java.util.Optional;

import org.springframework.data.domain.Page;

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

import org.springframework.security.access.prepost.PreAuthorize;

import com.example.demo.model.Course;

import com.example.demo.model.Student;

import com.example.demo.service.CourseService;

import com.example.demo.service.StudentService;

import jakarta.validation.Valid;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/students")

public class StudentController {

    private static final int PAGE_SIZE = 5;

    private final StudentService studentService;

    private final CourseService courseService;

    public StudentController(StudentService studentService, CourseService courseService) {

        this.studentService = studentService;

        this.courseService = courseService;

    }

    @InitBinder("student")

    void initBinder(WebDataBinder binder) {

        binder.setDisallowedFields("id");

    }

    @ModelAttribute("courses")

    public List<Course> courses() {

        return courseService.getAllCourses();

    }

    private void resolveCourse(Student student, BindingResult result) {

        Long courseId = student.getCourse() == null ? null : student.getCourse().getId();

        if (courseId == null) {

            result.rejectValue("course", "required", "Course is required");

            return;

        }

        Optional<Course> course = courseService.getCourseById(courseId);

        if (course.isEmpty()) {

            result.rejectValue("course", "invalid", "Selected course does not exist");

        } else {

            student.setCourse(course.get());

        }

    }

    @GetMapping

    public String list(@RequestParam(defaultValue = "") String keyword,

                       @RequestParam(defaultValue = "0") int page,

                       Model model) {

        Page<Student> students = studentService.getStudents(keyword, page, PAGE_SIZE);

        model.addAttribute("students", students);

        model.addAttribute("keyword", keyword);

        return "students/index";

    }

    @GetMapping("/new")

    public String newForm(Model model) {

        Student student = new Student();

        student.setCourse(new Course());

        model.addAttribute("student", student);

        return "students/form";

    }

    @PostMapping

    public String save(@Valid @ModelAttribute("student") Student student,

                       BindingResult result, RedirectAttributes ra) {

        resolveCourse(student, result);

        if (!result.hasFieldErrors("email")

                && studentService.isEmailTaken(student.getEmail(), null)) {

            result.rejectValue("email", "duplicate", "Email already exists");

        }

        if (result.hasErrors()) {

            return "students/form";

        }

        studentService.saveStudent(student);

        ra.addFlashAttribute("message", "Student added successfully");

        return "redirect:/students";

    }

    @GetMapping("/edit/{id}")

    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {

Optional<Student> student = studentService.getStudentById(id);

        if (student.isEmpty()) {

            ra.addFlashAttribute("error", "Student with id " + id + " not found");

            return "redirect:/students";

        }

        model.addAttribute("student", student.get());

        return "students/form";

    }

    @PostMapping("/edit/{id}")

    public String update(@PathVariable Long id,

                         @Valid @ModelAttribute("student") Student student,

                         BindingResult result, RedirectAttributes ra) {

        student.setId(id);

        if (studentService.getStudentById(id).isEmpty()) {

            ra.addFlashAttribute("error", "Student with id " + id + " not found");

            return "redirect:/students";

        }

        resolveCourse(student, result);

        if (!result.hasFieldErrors("email")

                && studentService.isEmailTaken(student.getEmail(), id)) {

            result.rejectValue("email", "duplicate", "Email already exists");

        }

        if (result.hasErrors()) {

            return "students/form";

        }

        studentService.saveStudent(student);

        ra.addFlashAttribute("message", "Student with id " + id + " updated successfully");

        return "redirect:/students";

    }

    @PreAuthorize("hasRole('ADMIN')")

    @PostMapping("/delete/{id}")

    public String delete(@PathVariable Long id, RedirectAttributes ra) {

        if (studentService.getStudentById(id).isEmpty()) {

            ra.addFlashAttribute("error", "Student with id " + id + " not found, nothing deleted");

        } else {

            studentService.deleteStudentById(id);

            ra.addFlashAttribute("message", "Student with id " + id + " deleted");

        }

        return "redirect:/students";

    }

}
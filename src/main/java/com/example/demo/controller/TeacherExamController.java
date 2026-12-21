package com.example.demo.controller;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.AppUser;
import com.example.demo.model.Exam;
import com.example.demo.model.ExamResult;
import com.example.demo.model.Role;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.ExamResultRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.ExamService;
import com.example.demo.service.ExamResultService;

@Controller
@RequestMapping("/teacher/exams")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherExamController {

    private final ExamService examService;
    private final ExamResultService resultService;
    private final ExamResultRepository resultRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    public TeacherExamController(
            ExamService examService,
            ExamResultService resultService,
            ExamResultRepository resultRepository,
            EnrollmentRepository enrollmentRepository,
            TeacherRepository teacherRepository,
            UserRepository userRepository) {

        this.examService = examService;
        this.resultService = resultService;
        this.resultRepository = resultRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
    }

    // 1. Teacher Exam List
    @GetMapping
    public String index(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Exam> exams =
                examService.getExamsByTeacherId(
                        teacher.getId());

        model.addAttribute("teacher", teacher);
        model.addAttribute("exams", exams);

        return "teacher/exams/index";
    }

    // 2. View Students and Results
    @GetMapping("/{examId}/students")
    public String students(
            @PathVariable Long examId,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        Teacher teacher = getLoggedInTeacher(authentication);

        Exam exam = examService
                .getExamByIdAndTeacherId(
                        examId, teacher.getId())
                .orElse(null);

        if (exam == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Exam not found or you do not have permission.");

            return "redirect:/teacher/exams";
        }

        List<Student> students =
                enrollmentRepository.findStudentsByCourseId(
                        exam.getCourse().getId());

        List<ExamResult> results =
                resultRepository.findResultsWithStudentByExamId(
                        examId);

        Map<Long, ExamResult> resultMap = results.stream()
                .collect(Collectors.toMap(
                        result -> result.getStudent().getId(),
                        Function.identity(),
                        (existing, replacement) -> existing
                ));

        model.addAttribute("teacher", teacher);
        model.addAttribute("exam", exam);
        model.addAttribute("students", students);
        model.addAttribute("results", results);
        model.addAttribute("resultMap", resultMap);

        return "teacher/exams/students";
    }

    // 3. Save or Update Student Result
    @PostMapping("/{examId}/save-result")
    public String saveResult(
            @PathVariable Long examId,
            @RequestParam Long studentId,
            @RequestParam Double marksObtained,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {

            Teacher teacher =
                    getLoggedInTeacher(authentication);

            resultService.saveTeacherResult(
                    teacher.getId(),
                    examId,
                    studentId,
                    marksObtained);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Student result saved successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/teacher/exams/"
                + examId + "/students";
    }

    // 4. Get Logged-in Teacher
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

        return teacherRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Teacher profile not found."));
    }
}
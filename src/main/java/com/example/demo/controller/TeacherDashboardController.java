package com.example.demo.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.AppUser;
import com.example.demo.model.Course;
import com.example.demo.model.Exam;
import com.example.demo.model.Role;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;

import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.UserRepository;

import com.example.demo.service.ExamService;

@Controller
@RequestMapping("/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherDashboardController {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final ExamService examService;

    public TeacherDashboardController(
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            ExamService examService) {

        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.examService = examService;
    }

    // ================= GET LOGGED-IN TEACHER =================

    private Teacher getLoggedInTeacher(
            Authentication authentication) {

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"));

        if (user.getRole() != Role.TEACHER) {
            throw new IllegalStateException(
                    "Invalid teacher account");
        }

        return teacherRepository
                .findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Teacher profile not found"));
    }

    // ================= TEACHER DASHBOARD =================

    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Course> courses =
                courseRepository.findByTeacherId(
                        teacher.getId());

        List<Student> students =
                enrollmentRepository.findStudentsByTeacherId(
                        teacher.getId());

        List<Exam> exams =
                examService.getExamsByTeacherId(
                        teacher.getId());

        model.addAttribute("teacher", teacher);

        model.addAttribute("courses", courses);
        model.addAttribute("courseCount", courses.size());

        model.addAttribute("students", students);
        model.addAttribute("studentCount", students.size());

        model.addAttribute("exams", exams);
        model.addAttribute("examCount", exams.size());

        return "teacher/dashboard";
    }

    // ================= MY COURSES =================

    @GetMapping("/courses")
    public String myCourses(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Course> courses =
                courseRepository.findByTeacherId(
                        teacher.getId());

        model.addAttribute("teacher", teacher);
        model.addAttribute("courses", courses);
        model.addAttribute("courseCount", courses.size());

        return "teacher/courses";
    }

    // ================= MY STUDENTS =================

    @GetMapping("/students")
    public String myStudents(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Student> students =
                enrollmentRepository.findStudentsByTeacherId(
                        teacher.getId());

        model.addAttribute("teacher", teacher);
        model.addAttribute("students", students);
        model.addAttribute("studentCount", students.size());

        return "teacher/students";
    }
}

package com.example.demo.controller;

import java.util.Optional;
import java.util.Collections;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.model.AttendanceStatus;
import com.example.demo.model.AppUser;
import com.example.demo.model.Student;

import com.example.demo.repository.UserRepository;
import com.example.demo.repository.StudentRepository;

import com.example.demo.service.AttendanceService;
import com.example.demo.service.EnrollmentService;
import com.example.demo.service.ExamResultService;
import com.example.demo.service.FeeService;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentDashboardController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentService enrollmentService;
    private final AttendanceService attendanceService;
    private final ExamResultService examResultService;
    private final FeeService feeService;

    public StudentDashboardController(
            UserRepository userRepository,
            StudentRepository studentRepository,
            EnrollmentService enrollmentService,
            AttendanceService attendanceService,
            ExamResultService examResultService,
            FeeService feeService) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.enrollmentService = enrollmentService;
        this.attendanceService = attendanceService;
        this.examResultService = examResultService;
        this.feeService = feeService;
    }

    // STUDENT DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(
            Authentication authentication,
            Model model) {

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
            model.addAttribute("enrollments",
                    enrollmentService.getCoursesByStudentId(
                            profile.get().getId()));
        } else {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("enrollments",
                    Collections.emptyList());
        }

        return "student/dashboard";
    }

    // STUDENT PROFILE
    @GetMapping("/profile")
    public String profile(
            Authentication authentication,
            Model model) {

        Optional<AppUser> account =
                userRepository.findByUsername(authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();
        model.addAttribute("account", user);

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            model.addAttribute("profileNotFound", true);
            return "student/profile";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(user.getEmail());

        if (profile.isPresent()) {
            model.addAttribute("profile", profile.get());
            model.addAttribute("profileNotFound", false);
        } else {
            model.addAttribute("profileNotFound", true);
        }

        return "student/profile";
    }

 // MY COURSES
    @GetMapping("/courses")
    public String myCourses(
            Authentication authentication,
            Model model) {

        model.addAttribute("active", "courses");
        model.addAttribute("profileNotFound", true);
        model.addAttribute("enrollments",
                Collections.emptyList());

        Optional<AppUser> account =
                userRepository.findByUsername(
                        authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();

        model.addAttribute("account", user);

        if (user.getEmail() == null ||
                user.getEmail().isBlank()) {

            return "student/courses";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(
                        user.getEmail());

        if (profile.isEmpty()) {
            return "student/courses";
        }

        Student student = profile.get();

        model.addAttribute("profile", student);
        model.addAttribute("profileNotFound", false);

        model.addAttribute("enrollments",
                enrollmentService.getAllEnrollments()
                        .stream()
                        .filter(e -> e.getStudent() != null
                                && e.getStudent().getId()
                                .equals(student.getId()))
                        .toList());

        return "student/courses";
    }
    // MY ATTENDANCE
    @GetMapping("/attendance")
    public String myAttendance(
            Authentication authentication,
            Model model) {

        Optional<AppUser> account =
                userRepository.findByUsername(authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();
        model.addAttribute("account", user);

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("attendances",
                    Collections.emptyList());
            return "student/attendance";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(user.getEmail());

        if (profile.isEmpty()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("attendances",
                    Collections.emptyList());
            return "student/attendance";
        }

        Student student = profile.get();

        model.addAttribute("profileNotFound", false);
        model.addAttribute("attendances",
                attendanceService.getStudentAttendance(student.getId()));

        model.addAttribute("presentCount",
                attendanceService.countByStudentAndStatus(
                        student.getId(), AttendanceStatus.PRESENT));

        model.addAttribute("absentCount",
                attendanceService.countByStudentAndStatus(
                        student.getId(), AttendanceStatus.ABSENT));

        model.addAttribute("lateCount",
                attendanceService.countByStudentAndStatus(
                        student.getId(), AttendanceStatus.LATE));

        model.addAttribute("excusedCount",
                attendanceService.countByStudentAndStatus(
                        student.getId(), AttendanceStatus.EXCUSED));

        return "student/attendance";
    }

    // MY EXAM RESULTS
    @GetMapping("/exam-results")
    public String myExamResults(
            Authentication authentication,
            Model model) {

        model.addAttribute("active", "exam-results");

        Optional<AppUser> account =
                userRepository.findByUsername(authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();
        model.addAttribute("account", user);

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("results",
                    Collections.emptyList());
            return "student/exam-results";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(user.getEmail());

        if (profile.isEmpty()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("results",
                    Collections.emptyList());
        } else {
            Student student = profile.get();

            model.addAttribute("profile", student);
            model.addAttribute("profileNotFound", false);
            model.addAttribute("results",
                    examResultService.getResultsByStudent(
                            student.getId()));
        }

        return "student/exam-results";
    }

    // MY FEES
    @GetMapping("/fees")
    public String myFees(
            Authentication authentication,
            Model model) {

        model.addAttribute("active", "fees");

        Optional<AppUser> account =
                userRepository.findByUsername(authentication.getName());

        if (account.isEmpty()) {
            return "redirect:/login";
        }

        AppUser user = account.get();
        model.addAttribute("account", user);

        if (user.getEmail() == null || user.getEmail().isBlank()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("fees",
                    Collections.emptyList());
            return "student/fees";
        }

        Optional<Student> profile =
                studentRepository.findByEmailIgnoreCase(user.getEmail());

        if (profile.isEmpty()) {
            model.addAttribute("profileNotFound", true);
            model.addAttribute("fees",
                    Collections.emptyList());
        } else {
            Student student = profile.get();

            model.addAttribute("profile", student);
            model.addAttribute("profileNotFound", false);
            model.addAttribute("fees",
                    feeService.getFeesByStudent(student.getId()));
        }

        return "student/fees";
    }
}


package com.example.demo.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.AppUser;
import com.example.demo.model.Attendance;
import com.example.demo.model.AttendanceStatus;
import com.example.demo.model.Course;
import com.example.demo.model.Role;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AttendanceService;

@Controller
@RequestMapping("/teacher/attendance")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherAttendanceController {

    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final AttendanceService attendanceService;

    public TeacherAttendanceController(
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            UserRepository userRepository,
            AttendanceService attendanceService) {

        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.attendanceService = attendanceService;
    }

    // Attendance Course List
    @GetMapping
    public String attendancePage(
            Authentication authentication,
            Model model) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Course> courses =
                courseRepository.findByTeacherId(teacher.getId());

        model.addAttribute("teacher", teacher);
        model.addAttribute("courses", courses);
        model.addAttribute("attendanceDate", LocalDate.now());

        return "teacher/attendance/index";
    }

    // Course Students
    @GetMapping("/students")
    public String courseStudents(
            @RequestParam Long courseId,
            Authentication authentication,
            Model model,
            RedirectAttributes ra) {

        Teacher teacher = getLoggedInTeacher(authentication);

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found."));

        if (course.getTeacher() == null
                || !course.getTeacher().getId().equals(teacher.getId())) {

            ra.addFlashAttribute(
                    "errorMessage",
                    "You are not assigned to this course.");

            return "redirect:/teacher/attendance";
        }

        List<Student> students =
                enrollmentRepository.findStudentsByCourseId(courseId);

        model.addAttribute("teacher", teacher);
        model.addAttribute("course", course);
        model.addAttribute("students", students);
        model.addAttribute("attendanceDate", LocalDate.now());
        model.addAttribute(
                "attendanceStatuses",
                AttendanceStatus.values());

        return "teacher/attendance/students";
    }

    // Mark Attendance
    @PostMapping("/mark")
    public String markAttendance(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam LocalDate attendanceDate,
            @RequestParam AttendanceStatus status,
            @RequestParam(required = false) String remarks,
            Authentication authentication,
            RedirectAttributes ra) {

        Teacher teacher = getLoggedInTeacher(authentication);

        try {
            attendanceService.markTeacherAttendance(
                    teacher.getId(),
                    studentId,
                    courseId,
                    attendanceDate,
                    status,
                    remarks);

            ra.addFlashAttribute(
                    "successMessage",
                    "Attendance recorded successfully!");

        } catch (IllegalArgumentException e) {

            ra.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/teacher/attendance/students?courseId="
                + courseId;
    }

    // Teacher Attendance History
    @GetMapping("/history")
    public String attendanceHistory(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate attendanceDate,
            Authentication authentication,
            Model model,
            RedirectAttributes ra) {

        Teacher teacher = getLoggedInTeacher(authentication);

        List<Course> courses =
                courseRepository.findByTeacherId(teacher.getId());

        // Validate selected course belongs to logged-in teacher
        if (courseId != null) {

            Course selectedCourse = courseRepository.findById(courseId)
                    .orElse(null);

            if (selectedCourse == null
                    || selectedCourse.getTeacher() == null
                    || !selectedCourse.getTeacher()
                            .getId().equals(teacher.getId())) {

                ra.addFlashAttribute(
                        "errorMessage",
                        "You are not assigned to this course.");

                return "redirect:/teacher/attendance/history";
            }
        }

        List<Attendance> attendanceRecords =
                attendanceService.getTeacherAttendanceHistory(
                        teacher.getId(),
                        courseId,
                        attendanceDate);

        model.addAttribute("teacher", teacher);
        model.addAttribute("courses", courses);
        model.addAttribute("attendanceRecords", attendanceRecords);
        model.addAttribute("attendanceStatuses",
                AttendanceStatus.values());

        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("attendanceDate", attendanceDate);

        return "teacher/attendance/history";
    }

    // Get Logged-in Teacher
    private Teacher getLoggedInTeacher(
            Authentication authentication) {

        AppUser user = userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (user.getRole() != Role.TEACHER) {
            throw new IllegalStateException(
                    "Invalid teacher account.");
        }

        return teacherRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Teacher profile not found."));
    }
}

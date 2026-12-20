
package com.example.demo.controller;

import java.time.LocalDate;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.model.AttendanceStatus;
import com.example.demo.service.AttendanceService;
import com.example.demo.service.CourseService;
import com.example.demo.service.StudentService;

@Controller
@RequestMapping("/admin/attendance")
@PreAuthorize("hasRole('ADMIN')")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final CourseService courseService;
    private final StudentService studentService;

    public AttendanceController(
            AttendanceService attendanceService,
            CourseService courseService,
            StudentService studentService) {
        this.attendanceService = attendanceService;
        this.courseService = courseService;
        this.studentService = studentService;
    }

    @GetMapping
    public String attendancePage(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("students",
                studentService.getStudents("", 0, 100).getContent());
        model.addAttribute("attendanceStatuses",
                AttendanceStatus.values());
        model.addAttribute("attendanceDate", LocalDate.now());

        return "admin/attendance/index";
    }

    @PostMapping("/mark")
    public String markAttendance(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam LocalDate attendanceDate,
            @RequestParam AttendanceStatus status,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {

        try {
            attendanceService.markAttendance(
                    studentId,
                    courseId,
                    attendanceDate,
                    status,
                    remarks);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Attendance recorded successfully!");

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/admin/attendance";
    }

    @GetMapping("/history")
    public String attendanceHistory(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) LocalDate date,
            Model model) {

        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("selectedDate",
                date != null ? date : LocalDate.now());

        if (courseId != null) {
            model.addAttribute("attendances",
                    attendanceService.getCourseAttendance(
                            courseId,
                            date != null ? date : LocalDate.now()));
        }

        return "admin/attendance/history";
    }
}

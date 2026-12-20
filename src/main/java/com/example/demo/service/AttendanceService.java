
package com.example.demo.service;

import java.time.LocalDate;
import java.util.List;

import com.example.demo.model.Attendance;
import com.example.demo.model.AttendanceStatus;

public interface AttendanceService {

    // Record attendance for Admin
    Attendance markAttendance(
            Long studentId,
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status,
            String remarks
    );

    // Record attendance for Teacher
    Attendance markTeacherAttendance(
            Long teacherId,
            Long studentId,
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status,
            String remarks
    );

    // Get attendance by student
    List<Attendance> getStudentAttendance(Long studentId);

    // Get attendance by course and date
    List<Attendance> getCourseAttendance(
            Long courseId,
            LocalDate attendanceDate
    );

    // Count attendance by status
    long countByStudentAndStatus(
            Long studentId,
            AttendanceStatus status
    );

    // Get Teacher Attendance History
    List<Attendance> getTeacherAttendanceHistory(
            Long teacherId,
            Long courseId,
            LocalDate attendanceDate
    );
}

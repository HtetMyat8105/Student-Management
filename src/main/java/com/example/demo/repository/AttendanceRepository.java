
package com.example.demo.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Attendance;
import com.example.demo.model.AttendanceStatus;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    // Student Attendance History
    @Query("SELECT a FROM Attendance a "
            + "JOIN FETCH a.course "
            + "WHERE a.student.id = :studentId "
            + "ORDER BY a.attendanceDate DESC")
    List<Attendance> findByStudentIdOrderByAttendanceDateDesc(
            @Param("studentId") Long studentId);

    // Course Attendance by Date
    @Query("SELECT a FROM Attendance a "
            + "JOIN FETCH a.student "
            + "WHERE a.course.id = :courseId "
            + "AND a.attendanceDate = :attendanceDate")
    List<Attendance> findByCourseIdAndAttendanceDate(
            @Param("courseId") Long courseId,
            @Param("attendanceDate") LocalDate attendanceDate);

    // Find Attendance by Student, Course and Date
    Optional<Attendance> findByStudentIdAndCourseIdAndAttendanceDate(
            Long studentId,
            Long courseId,
            LocalDate attendanceDate);

    // Count Student Attendance by Status
    long countByStudentIdAndStatus(
            Long studentId,
            AttendanceStatus status);

    // Count Course Attendance by Date and Status
    long countByCourseIdAndAttendanceDateAndStatus(
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status);

    // Check Duplicate Attendance
    boolean existsByStudentIdAndCourseIdAndAttendanceDate(
            Long studentId,
            Long courseId,
            LocalDate attendanceDate);

    // Teacher Attendance History
    @Query("SELECT a FROM Attendance a "
            + "JOIN FETCH a.student "
            + "JOIN FETCH a.course "
            + "WHERE a.course.teacher.id = :teacherId "
            + "AND (:courseId IS NULL OR a.course.id = :courseId) "
            + "AND (:attendanceDate IS NULL "
            + "OR a.attendanceDate = :attendanceDate) "
            + "ORDER BY a.attendanceDate DESC")
    List<Attendance> findTeacherAttendanceHistory(
            @Param("teacherId") Long teacherId,
            @Param("courseId") Long courseId,
            @Param("attendanceDate") LocalDate attendanceDate);
}

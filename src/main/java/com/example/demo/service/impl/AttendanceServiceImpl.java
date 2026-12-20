
package com.example.demo.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Attendance;
import com.example.demo.model.AttendanceStatus;
import com.example.demo.model.Course;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;
import com.example.demo.repository.AttendanceRepository;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.service.AttendanceService;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final EnrollmentRepository enrollmentRepository;

    public AttendanceServiceImpl(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            TeacherRepository teacherRepository,
            EnrollmentRepository enrollmentRepository) {

        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    // Admin Attendance
    @Override
    public Attendance markAttendance(
            Long studentId,
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status,
            String remarks) {

        return saveAttendance(
                studentId,
                courseId,
                attendanceDate,
                status,
                remarks);
    }

    // Teacher Attendance
    @Override
    public Attendance markTeacherAttendance(
            Long teacherId,
            Long studentId,
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status,
            String remarks) {

        if (teacherId == null) {
            throw new IllegalArgumentException("Teacher is required.");
        }

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found."));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found."));

        if (course.getTeacher() == null
                || !course.getTeacher().getId().equals(teacher.getId())) {

            throw new IllegalArgumentException(
                    "You are not assigned to this course.");
        }

        if (!enrollmentRepository
                .existsByStudentIdAndCourseId(studentId, courseId)) {

            throw new IllegalArgumentException(
                    "This student is not enrolled in your course.");
        }

        return saveAttendance(
                studentId,
                courseId,
                attendanceDate,
                status,
                remarks);
    }

    // Common Attendance Saving Method
    private Attendance saveAttendance(
            Long studentId,
            Long courseId,
            LocalDate attendanceDate,
            AttendanceStatus status,
            String remarks) {

        if (studentId == null || courseId == null
                || attendanceDate == null || status == null) {

            throw new IllegalArgumentException(
                    "Student, course, date and status are required.");
        }

        if (attendanceDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Attendance date cannot be in the future.");
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found."));

        boolean alreadyMarked =
                attendanceRepository
                        .existsByStudentIdAndCourseIdAndAttendanceDate(
                                studentId, courseId, attendanceDate);

        if (alreadyMarked) {
            throw new IllegalArgumentException(
                    "Attendance has already been recorded for this student.");
        }

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setCourse(course);
        attendance.setAttendanceDate(attendanceDate);
        attendance.setStatus(status);
        attendance.setRemarks(remarks);

        return attendanceRepository.save(attendance);
    }

    // Get Student Attendance
    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getStudentAttendance(Long studentId) {

        return attendanceRepository
                .findByStudentIdOrderByAttendanceDateDesc(studentId);
    }

    // Get Course Attendance
    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getCourseAttendance(
            Long courseId,
            LocalDate attendanceDate) {

        return attendanceRepository
                .findByCourseIdAndAttendanceDate(courseId, attendanceDate);
    }

    // Count Attendance by Status
    @Override
    @Transactional(readOnly = true)
    public long countByStudentAndStatus(
            Long studentId,
            AttendanceStatus status) {

        return attendanceRepository
                .countByStudentIdAndStatus(studentId, status);
    }

    // Teacher Attendance History
    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getTeacherAttendanceHistory(
            Long teacherId,
            Long courseId,
            LocalDate attendanceDate) {

        return attendanceRepository.findTeacherAttendanceHistory(
                teacherId,
                courseId,
                attendanceDate);
    }
}

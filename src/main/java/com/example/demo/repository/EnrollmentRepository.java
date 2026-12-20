
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;
import com.example.demo.model.Student;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(
            Long studentId, Long courseId);

    long countByCourseId(Long courseId);

    long countByStudentId(Long studentId);

    // Get enrolled courses only
    @Query("SELECT e.course FROM Enrollment e "
            + "WHERE e.student.id = :studentId "
            + "ORDER BY e.enrollmentDate DESC")
    List<Course> findCoursesByStudentId(
            @Param("studentId") Long studentId);

    // Get full enrollment records with course details
    @Query("SELECT e FROM Enrollment e "
            + "JOIN FETCH e.course "
            + "WHERE e.student.id = :studentId "
            + "ORDER BY e.enrollmentDate DESC")
    List<Enrollment> findEnrollmentsByStudentId(
            @Param("studentId") Long studentId);

    // Get students assigned to a teacher's courses
    @Query("SELECT DISTINCT e.student FROM Enrollment e "
            + "JOIN e.course c "
            + "WHERE c.teacher.id = :teacherId "
            + "ORDER BY e.student.name ASC")
    List<Student> findStudentsByTeacherId(
            @Param("teacherId") Long teacherId);

    // Get students enrolled in a course
    @Query("SELECT DISTINCT e.student FROM Enrollment e "
            + "WHERE e.course.id = :courseId "
            + "ORDER BY e.student.name ASC")
    List<Student> findStudentsByCourseId(
            @Param("courseId") Long courseId);
}

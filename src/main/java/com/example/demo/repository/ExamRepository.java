
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByCourseIdOrderByExamDateDesc(Long courseId);

    List<Exam> findAllByOrderByExamDateDesc();

    boolean existsByExamNameIgnoreCaseAndCourseId(
            String examName, Long courseId);

    // Get exams assigned to a teacher's courses
    @Query("SELECT e FROM Exam e "
            + "JOIN FETCH e.course c "
            + "WHERE c.teacher.id = :teacherId "
            + "ORDER BY e.examDate DESC")
    List<Exam> findExamsByTeacherId(
            @Param("teacherId") Long teacherId);

    // Get one exam belonging to a specific teacher
    @Query("SELECT e FROM Exam e "
            + "JOIN FETCH e.course c "
            + "WHERE e.id = :examId "
            + "AND c.teacher.id = :teacherId")
    java.util.Optional<Exam> findByIdAndTeacherId(
            @Param("examId") Long examId,
            @Param("teacherId") Long teacherId);
}


package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.ExamResult;

public interface ExamResultRepository
        extends JpaRepository<ExamResult, Long> {

    List<ExamResult> findByExamId(Long examId);

    List<ExamResult> findByStudentId(Long studentId);

    Optional<ExamResult> findByExamIdAndStudentId(
            Long examId, Long studentId);

    boolean existsByExamIdAndStudentId(
            Long examId, Long studentId);

    // Get exam results with student and course details
    @Query("SELECT r FROM ExamResult r "
            + "JOIN FETCH r.student "
            + "JOIN FETCH r.exam e "
            + "JOIN FETCH e.course "
            + "WHERE e.id = :examId "
            + "ORDER BY r.student.name ASC")
    List<ExamResult> findResultsWithStudentByExamId(
            @Param("examId") Long examId);

    // Get results belonging to a teacher's courses
    @Query("SELECT r FROM ExamResult r "
            + "JOIN FETCH r.student "
            + "JOIN FETCH r.exam e "
            + "JOIN FETCH e.course c "
            + "WHERE c.teacher.id = :teacherId "
            + "ORDER BY e.examDate DESC")
    List<ExamResult> findResultsByTeacherId(
            @Param("teacherId") Long teacherId);
}

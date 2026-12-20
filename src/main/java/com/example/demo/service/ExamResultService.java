
package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.ExamResult;

public interface ExamResultService {

    List<ExamResult> getAllResults();

    Optional<ExamResult> getResultById(Long id);

    List<ExamResult> getResultsByExam(Long examId);

    List<ExamResult> getResultsByStudent(Long studentId);

    ExamResult saveResult(ExamResult result);

    void deleteResult(Long id);

    // Teacher: Save exam result for assigned course students
    ExamResult saveTeacherResult(
            Long teacherId,
            Long examId,
            Long studentId,
            Double marksObtained);
}

package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.Exam;

public interface ExamService {

    // Admin
    List<Exam> getAllExams();

    Optional<Exam> getExamById(Long id);

    List<Exam> getExamsByCourse(Long courseId);

    Exam saveExam(Exam exam);

    void deleteExam(Long id);

    // Teacher
    List<Exam> getExamsByTeacherId(Long teacherId);

    Optional<Exam> getExamByIdAndTeacherId(
            Long examId, Long teacherId);
}
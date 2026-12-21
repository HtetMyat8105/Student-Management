package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.demo.model.Course;
import com.example.demo.model.Exam;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.ExamRepository;
import com.example.demo.service.ExamService;

@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final CourseRepository courseRepository;

    public ExamServiceImpl(
            ExamRepository examRepository,
            CourseRepository courseRepository) {

        this.examRepository = examRepository;
        this.courseRepository = courseRepository;
    }

    // ================= ADMIN =================

    @Override
    public List<Exam> getAllExams() {
        return examRepository.findAllByOrderByExamDateDesc();
    }

    @Override
    public Optional<Exam> getExamById(Long id) {
        return examRepository.findById(id);
    }

    @Override
    public List<Exam> getExamsByCourse(Long courseId) {
        return examRepository
                .findByCourseIdOrderByExamDateDesc(courseId);
    }

    @Override
    public Exam saveExam(Exam exam) {

        if (exam.getTotalMarks() == null
                || exam.getTotalMarks() <= 0) {
            throw new IllegalArgumentException(
                    "Total marks must be greater than zero.");
        }

        if (exam.getPassingMarks() == null
                || exam.getPassingMarks() < 0
                || exam.getPassingMarks() > exam.getTotalMarks()) {
            throw new IllegalArgumentException(
                    "Invalid passing marks.");
        }

        if (exam.getExamDate() == null) {
            throw new IllegalArgumentException(
                    "Exam date is required.");
        }

        if (exam.getCourse() == null
                || exam.getCourse().getId() == null) {
            throw new IllegalArgumentException(
                    "Course is required.");
        }

        Course course = courseRepository
                .findById(exam.getCourse().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Course not found."));

        Exam existingExam;

        if (exam.getId() != null) {
            existingExam = examRepository
                    .findById(exam.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Exam not found."));
        } else {
            existingExam = new Exam();
        }

        existingExam.setExamName(exam.getExamName());
        existingExam.setCourse(course);
        existingExam.setExamDate(exam.getExamDate());
        existingExam.setTotalMarks(exam.getTotalMarks());
        existingExam.setPassingMarks(exam.getPassingMarks());
        existingExam.setDescription(exam.getDescription());

        return examRepository.save(existingExam);
    }

    @Override
    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    // ================= TEACHER =================

    @Override
    public List<Exam> getExamsByTeacherId(Long teacherId) {
        return examRepository.findExamsByTeacherId(teacherId);
    }

    @Override
    public Optional<Exam> getExamByIdAndTeacherId(
            Long examId, Long teacherId) {

        return examRepository.findByIdAndTeacherId(
                examId, teacherId);
    }
}
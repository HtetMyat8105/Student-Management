
package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Course;
import com.example.demo.model.Exam;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.ExamRepository;
import com.example.demo.service.ExamService;

@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final CourseRepository courseRepository;

    public ExamServiceImpl(
            ExamRepository examRepository,
            CourseRepository courseRepository) {
        this.examRepository = examRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Exam> getAllExams() {
        return examRepository.findAllByOrderByExamDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Exam> getExamById(Long id) {
        return examRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Exam> getExamsByCourse(Long courseId) {
        return examRepository.findByCourseIdOrderByExamDateDesc(courseId);
    }

    @Override
    public Exam saveExam(Exam exam) {

        if (exam.getTotalMarks() == null
                || exam.getPassingMarks() == null) {
            throw new IllegalArgumentException(
                    "Total marks and passing marks are required.");
        }

        if (exam.getPassingMarks() > exam.getTotalMarks()) {
            throw new IllegalArgumentException(
                    "Passing marks cannot exceed total marks.");
        }

        if (exam.getExamDate() == null) {
            throw new IllegalArgumentException(
                    "Exam date is required.");
        }

        if (exam.getCourse() == null
                || exam.getCourse().getId() == null) {
            throw new IllegalArgumentException(
                    "Please select a course.");
        }

        Course course = courseRepository.findById(
                exam.getCourse().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Selected course not found."));

        Exam examToSave;

        if (exam.getId() != null) {

            examToSave = examRepository.findById(exam.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Exam not found."));

        } else {
            examToSave = new Exam();
        }

        examToSave.setExamName(exam.getExamName());
        examToSave.setCourse(course);
        examToSave.setExamDate(exam.getExamDate());
        examToSave.setTotalMarks(exam.getTotalMarks());
        examToSave.setPassingMarks(exam.getPassingMarks());
        examToSave.setDescription(exam.getDescription());

        return examRepository.save(examToSave);
    }

    @Override
    public void deleteExam(Long id) {
        if (!examRepository.existsById(id)) {
            throw new IllegalArgumentException("Exam not found.");
        }

        examRepository.deleteById(id);
    }
}

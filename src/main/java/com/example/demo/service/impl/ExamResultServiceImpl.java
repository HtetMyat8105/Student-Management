
package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Exam;
import com.example.demo.model.ExamResult;
import com.example.demo.model.Student;
import com.example.demo.model.Teacher;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.ExamRepository;
import com.example.demo.repository.ExamResultRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.service.ExamResultService;

@Service
@Transactional
public class ExamResultServiceImpl implements ExamResultService {

    private final ExamResultRepository resultRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final EnrollmentRepository enrollmentRepository;

    public ExamResultServiceImpl(
            ExamResultRepository resultRepository,
            ExamRepository examRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            EnrollmentRepository enrollmentRepository) {

        this.resultRepository = resultRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResult> getAllResults() {
        return resultRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ExamResult> getResultById(Long id) {
        return resultRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResult> getResultsByExam(Long examId) {
        return resultRepository.findByExamId(examId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResult> getResultsByStudent(Long studentId) {
        return resultRepository.findByStudentId(studentId);
    }

    // Admin: Save or update result
    @Override
    public ExamResult saveResult(ExamResult result) {

        if (result.getExam() == null
                || result.getExam().getId() == null) {
            throw new IllegalArgumentException(
                    "Please select an exam.");
        }

        if (result.getStudent() == null
                || result.getStudent().getId() == null) {
            throw new IllegalArgumentException(
                    "Please select a student.");
        }

        Exam exam = examRepository.findById(
                result.getExam().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Exam not found."));

        Student student = studentRepository.findById(
                result.getStudent().getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        validateMarks(result.getMarksObtained(), exam);

        ExamResult resultToSave;

        if (result.getId() != null) {
            resultToSave = resultRepository.findById(result.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Result not found."));
        } else {
            resultToSave = new ExamResult();
        }

        checkDuplicate(exam.getId(), student.getId(), result.getId());

        applyResult(resultToSave, exam, student,
                result.getMarksObtained());

        return resultRepository.save(resultToSave);
    }

    // Teacher: Save result only for assigned course
    @Override
    public ExamResult saveTeacherResult(
            Long teacherId,
            Long examId,
            Long studentId,
            Double marksObtained) {

        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found."));

        Exam exam = examRepository.findByIdAndTeacherId(
                examId, teacher.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "You are not assigned to this exam's course."));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        // Student must be enrolled in this exam's course
        boolean enrolled = enrollmentRepository
                .existsByStudentIdAndCourseId(
                        studentId, exam.getCourse().getId());

        if (!enrolled) {
            throw new IllegalArgumentException(
                    "This student is not enrolled in this course.");
        }

        validateMarks(marksObtained, exam);

        ExamResult result = resultRepository
                .findByExamIdAndStudentId(examId, studentId)
                .orElseGet(ExamResult::new);

        result.setExam(exam);
        result.setStudent(student);

        applyResult(result, exam, student, marksObtained);

        return resultRepository.save(result);
    }

    private void validateMarks(Double marks, Exam exam) {

        if (marks == null || marks < 0) {
            throw new IllegalArgumentException(
                    "Marks must be zero or greater.");
        }

        if (marks > exam.getTotalMarks()) {
            throw new IllegalArgumentException(
                    "Marks cannot exceed total marks.");
        }
    }

    private void checkDuplicate(
            Long examId,
            Long studentId,
            Long currentResultId) {

        Optional<ExamResult> existing =
                resultRepository.findByExamIdAndStudentId(
                        examId, studentId);

        if (existing.isPresent()
                && !existing.get().getId().equals(currentResultId)) {
            throw new IllegalArgumentException(
                    "This student already has a result for this exam.");
        }
    }

    private void applyResult(
            ExamResult result,
            Exam exam,
            Student student,
            Double marks) {

        double percentage =
                (marks / exam.getTotalMarks()) * 100.0;

        String grade;

        if (percentage >= 90) {
            grade = "A+";
        } else if (percentage >= 80) {
            grade = "A";
        } else if (percentage >= 70) {
            grade = "B";
        } else if (percentage >= 60) {
            grade = "C";
        } else if (percentage >= 50) {
            grade = "D";
        } else {
            grade = "F";
        }

        String status = marks >= exam.getPassingMarks()
                ? "PASS" : "FAIL";

        result.setExam(exam);
        result.setStudent(student);
        result.setMarksObtained(marks);
        result.setGrade(grade);
        result.setResultStatus(status);
    }

    @Override
    public void deleteResult(Long id) {

        if (!resultRepository.existsById(id)) {
            throw new IllegalArgumentException("Result not found.");
        }

        resultRepository.deleteById(id);
    }
}

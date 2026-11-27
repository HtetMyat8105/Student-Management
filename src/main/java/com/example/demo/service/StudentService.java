package com.example.demo.service;

import java.util.Optional;
import org.springframework.data.domain.Page;
import com.example.demo.model.Student;

public interface StudentService {
    Page<Student> getStudents(String keyword, int page, int size);
    Optional<Student> getStudentById(Long id);
    void saveStudent(Student student);
    void deleteStudentById(Long id);
    boolean isEmailTaken(String email, Long id);
}
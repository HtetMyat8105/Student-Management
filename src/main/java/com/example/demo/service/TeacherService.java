package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.dto.TeacherEditForm;
import com.example.demo.dto.TeacherForm;
import com.example.demo.model.Teacher;

public interface TeacherService {

    List<Teacher> getAllTeachers();

    Optional<Teacher> getTeacherById(Long id);

    Teacher saveTeacher(Teacher teacher);

    Teacher createTeacher(TeacherForm form);

    Teacher updateTeacher(Long id, TeacherEditForm form);

    void deleteTeacher(Long id);
}
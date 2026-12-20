package com.example.demo.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.TeacherForm;
import com.example.demo.model.AppUser;
import com.example.demo.model.Role;
import com.example.demo.model.Teacher;
import com.example.demo.repository.TeacherRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.TeacherService;
import com.example.demo.dto.TeacherEditForm;

@Service
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public TeacherServiceImpl(
            TeacherRepository teacherRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Teacher> getTeacherById(Long id) {
        return teacherRepository.findById(id);
    }

    @Override
    public Teacher saveTeacher(Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @Override
    public Teacher updateTeacher(Long id, TeacherEditForm form) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found."));

        teacher.setName(form.getName().trim());
        teacher.setPhone(form.getPhone());
        teacher.setSpecialization(form.getSpecialization());

        return teacherRepository.save(teacher);
    }
    
    @Override
    public Teacher createTeacher(TeacherForm form) {

        String username = form.getUsername().trim();
        String email = form.getEmail().trim();

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists.");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already exists.");
        }

        AppUser user = new AppUser();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.TEACHER);
        user.setEnabled(true);

        AppUser savedUser = userRepository.save(user);

        Teacher teacher = new Teacher();

        teacher.setUser(savedUser);
        teacher.setName(form.getName().trim());
        teacher.setPhone(form.getPhone());
        teacher.setSpecialization(form.getSpecialization());

        return teacherRepository.save(teacher);
    }

    @Override
    public void deleteTeacher(Long id) {

        Teacher teacher = teacherRepository.findById(id)
            .orElseThrow(() ->
                new IllegalArgumentException("Teacher not found."));

        AppUser user = teacher.getUser();

        // Delete Teacher Profile first
        teacherRepository.delete(teacher);

        // Then delete Teacher Login Account
        userRepository.delete(user);
    }
}
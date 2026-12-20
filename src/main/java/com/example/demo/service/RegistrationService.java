
package com.example.demo.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.RegisterForm;
import com.example.demo.model.AppUser;
import com.example.demo.model.Course;
import com.example.demo.model.Role;
import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CourseService courseService;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            CourseService courseService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.courseService = courseService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void register(RegisterForm form) {

        String username = form.getUsername().trim();
        String email = form.getEmail().trim().toLowerCase();

        // Check duplicate username
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "This username is already taken");
        }

        // Check duplicate email in users table
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "This email is already registered");
        }

        // Check duplicate email in students table
        if (studentRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new IllegalArgumentException(
                    "This student email already exists");
        }

        // Find selected course
        Course course = courseService.getCourseById(form.getCourseId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Selected course was not found"));

        // Create login account
        AppUser user = new AppUser();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        userRepository.save(user);

        // Create student profile
        Student student = new Student();

        student.setName(form.getName().trim());
        student.setEmail(email);
        student.setPhone(
                form.getPhone() == null ? null : form.getPhone().trim());
        student.setAge(form.getAge());
        student.setCourse(course);

        studentRepository.save(student);
    }
}

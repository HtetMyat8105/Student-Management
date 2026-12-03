package com.example.demo.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.example.demo.model.AppUser;
import com.example.demo.model.Course;
import com.example.demo.model.Role;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public DataInitializer(CourseRepository courseRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin-password}") String adminPassword) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        seedCourses();
        seedAdmin();
    }

    private void seedCourses() {
        if (courseRepository.count() == 0) {
            List.of("Java", "Spring Boot", "Web Development", "Database")
                    .forEach(name -> courseRepository.save(new Course(name)));
        }
    }

    private void seedAdmin() {
        if (!userRepository.existsByUsername("admin")) {
            AppUser admin = new AppUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(adminPassword));   // BCrypt hash
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
        }
    }
}
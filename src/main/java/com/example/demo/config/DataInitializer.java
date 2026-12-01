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
    private final String userPassword;

    public DataInitializer(CourseRepository courseRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.seed.admin-password}") String adminPassword,
                           @Value("${app.seed.user-password}") String userPassword) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
        this.userPassword = userPassword;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() == 0) {
            List.of("Java", "Spring Boot", "Web Development", "Database")
                    .forEach(n -> courseRepository.save(new Course(n)));
        }
        createUserIfMissing("admin", adminPassword, Role.ADMIN);
        createUserIfMissing("user", userPassword, Role.USER);
    }

    private void createUserIfMissing(
            String username,
            String rawPassword,
            Role role) {

        AppUser user = userRepository.findByUsername(username)
                .orElse(null);

        if (user == null) {

            user = new AppUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setRole(role);

            userRepository.save(user);

        } else if (role == Role.STUDENT && user.getRole() == Role.USER) {

            user.setRole(Role.STUDENT);

            userRepository.save(user);
        }
    }
}
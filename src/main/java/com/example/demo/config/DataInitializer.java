package com.example.demo.config;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.example.demo.model.Course;
import com.example.demo.repository.CourseRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;

    public DataInitializer(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public void run(String... args) {
        if (courseRepository.count() == 0) {
            List.of("Java", "Spring Boot", "Web Development", "Database")
                    .forEach(n -> courseRepository.save(new Course(n)));
        }
    }
}
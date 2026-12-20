
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCourseCodeIgnoreCase(String courseCode);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByCourseCodeIgnoreCaseAndIdNot(
            String courseCode, Long id);

    boolean existsByNameIgnoreCaseAndIdNot(
            String name, Long id);

    @Query("SELECT c FROM Course c WHERE "
            + "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Course> search(
            @Param("keyword") String keyword,
            Pageable pageable);

    // Find courses assigned to a teacher
    @Query("SELECT c FROM Course c "
            + "WHERE c.teacher.id = :teacherId "
            + "ORDER BY c.name ASC")
    List<Course> findByTeacherId(
            @Param("teacherId") Long teacherId);
}

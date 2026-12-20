
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    List<Student> findAllByOrderByIdAsc();

    @Query("SELECT s FROM Student s WHERE "
            + "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(s.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
            + "LOWER(s.course.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Student> search(
            @Param("keyword") String keyword,
            Pageable pageable);
}

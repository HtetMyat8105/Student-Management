
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Fee;

public interface FeeRepository extends JpaRepository<Fee, Long> {

    List<Fee> findByStudentId(Long studentId);

    List<Fee> findAllByOrderByDueDateDesc();

    List<Fee> findByPaymentStatus(String paymentStatus);

    long countByPaymentStatus(String paymentStatus);
}

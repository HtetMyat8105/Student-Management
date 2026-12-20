
package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import com.example.demo.model.Fee;

public interface FeeService {

    List<Fee> getAllFees();

    Optional<Fee> getFeeById(Long id);

    List<Fee> getFeesByStudent(Long studentId);

    Fee saveFee(Fee fee);

    void deleteFee(Long id);
}

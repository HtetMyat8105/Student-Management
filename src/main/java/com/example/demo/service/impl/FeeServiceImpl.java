
package com.example.demo.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.Fee;
import com.example.demo.model.Student;
import com.example.demo.repository.FeeRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.service.FeeService;

@Service
@Transactional
public class FeeServiceImpl implements FeeService {

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;

    public FeeServiceImpl(
            FeeRepository feeRepository,
            StudentRepository studentRepository) {
        this.feeRepository = feeRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fee> getAllFees() {
        return feeRepository.findAllByOrderByDueDateDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Fee> getFeeById(Long id) {
        return feeRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fee> getFeesByStudent(Long studentId) {
        return feeRepository.findByStudentId(studentId);
    }

    @Override
    public Fee saveFee(Fee fee) {

        if (fee.getStudent() == null
                || fee.getStudent().getId() == null) {
            throw new IllegalArgumentException(
                    "Please select a student.");
        }

        if (fee.getTotalAmount() == null
                || fee.getPaidAmount() == null
                || fee.getTotalAmount() <= 0
                || fee.getPaidAmount() < 0) {
            throw new IllegalArgumentException(
                    "Please enter valid fee amounts.");
        }

        if (fee.getPaidAmount() > fee.getTotalAmount()) {
            throw new IllegalArgumentException(
                    "Paid amount cannot exceed total amount.");
        }

        if (fee.getDueDate() == null) {
            throw new IllegalArgumentException(
                    "Due date is required.");
        }

        Student student = studentRepository.findById(
                fee.getStudent().getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Student not found."));

        Fee feeToSave;

        if (fee.getId() != null) {
            feeToSave = feeRepository.findById(fee.getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Fee not found."));
        } else {
            feeToSave = new Fee();
        }

        double total = fee.getTotalAmount();
        double paid = fee.getPaidAmount();
        double remaining = total - paid;

        String status;

        if (remaining == 0) {
            status = "PAID";
        } else if (fee.getDueDate().isBefore(LocalDate.now())) {
            status = "OVERDUE";
        } else if (paid > 0) {
            status = "PARTIAL";
        } else {
            status = "UNPAID";
        }

        feeToSave.setStudent(student);
        feeToSave.setFeeType(fee.getFeeType());
        feeToSave.setTotalAmount(total);
        feeToSave.setPaidAmount(paid);
        feeToSave.setDueDate(fee.getDueDate());
        feeToSave.setPaymentStatus(status);
        feeToSave.setRemarks(fee.getRemarks());

        if (paid > 0) {
            feeToSave.setPaymentDate(
                    fee.getPaymentDate() != null
                            ? fee.getPaymentDate()
                            : LocalDate.now());
        } else {
            feeToSave.setPaymentDate(null);
        }

        return feeRepository.save(feeToSave);
    }

    @Override
    public void deleteFee(Long id) {
        if (!feeRepository.existsById(id)) {
            throw new IllegalArgumentException("Fee not found.");
        }

        feeRepository.deleteById(id);
    }
}

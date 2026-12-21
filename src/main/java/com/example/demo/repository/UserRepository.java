package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.AppUser;
import com.example.demo.model.Role;

public interface UserRepository
        extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmailIgnoreCase(String email);

    // Forgot Password - Find User by Gmail
    Optional<AppUser> findByEmailIgnoreCase(String email);

    List<AppUser> findByRole(Role role);

    Optional<AppUser> findByIdAndRole(Long id, Role role);
}
package com.example.springbootij.repository;

import com.example.springbootij.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUserId(String userId);
    List<User> findByUserLabel(String userLabel);
    List<User> findByRole(User.UserRole role);
    boolean existsByUsername(String username);
    boolean existsByUserId(String userId);
}

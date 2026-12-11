package com.example.springbootij.repository;

import com.example.springbootij.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findById(String username);
    List<User> findByUsername(String username);
    List<User> findByRole(String role);
    List<User> deleteById(String username);
    List<User> deleteByUsername(String username);
    List<User> deleteByRole(String role);
}

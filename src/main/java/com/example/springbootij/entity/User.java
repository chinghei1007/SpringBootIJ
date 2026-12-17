package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

//CREATE TABLE users (
//        id            BIGINT AUTO_INCREMENT PRIMARY KEY,
//        username      VARCHAR(100) NOT NULL UNIQUE,
//        user_id       VARCHAR(100) NOT NULL UNIQUE,
//        user_label    VARCHAR(150) NOT NULL,
//password_hash VARCHAR(255) NOT NULL,
//role          ENUM('ADMIN','TEACHER','STUDENT') NOT NULL,
//created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
@Entity
@Table(name = "users")
@Getter @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 100) @Setter
    private String username;

    // School-issued ID: a student ID for students, or a teacher ID for teachers.
    @Column(name = "user_id", nullable = false, unique = true, length = 100) @Setter
    private String userId;

    // Preferred name to show in the interface.
    @Column(name = "user_label", nullable = false, length = 150) @Setter
    private String userLabel;

    @Column(name = "password_hash", nullable = false, length = 255) @Setter
    private String passwordHash;

    @Column(name = "role", nullable = false) @Setter @Enumerated(EnumType.STRING)
    private UserRole role;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public User(String username, String userId, String userLabel, String passwordHash, UserRole role) {
        this.username = username;
        this.userId = userId;
        this.userLabel = userLabel;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public enum UserRole {ADMIN, TEACHER, STUDENT}

}

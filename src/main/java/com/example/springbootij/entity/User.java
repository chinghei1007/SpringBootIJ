package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

//CREATE TABLE users (
//        id            BIGINT AUTO_INCREMENT PRIMARY KEY,
//        username      VARCHAR(100) NOT NULL UNIQUE,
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

    @Column(name = "password_hash", nullable = false, length = 255) @Setter
    private String passwordHash;

    @Column(name = "role", nullable = false) @Setter @Enumerated(EnumType.STRING)
    private UserRole role;
    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public User(String username, String passwordHash, UserRole role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public enum UserRole {ADMIN, TEACHER, STUDENT}

}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.sql.Time;

//CREATE TABLE users (
//        id            BIGINT AUTO_INCREMENT PRIMARY KEY,
//        username      VARCHAR(100) NOT NULL UNIQUE,
//password_hash VARCHAR(255) NOT NULL,
//role          ENUM('ADMIN','TEACHER','STUDENT') NOT NULL,
//created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
@Entity
@Table(name = "users")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "username", nullable = false)
    private String username;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(name = "created_at", nullable = false)
    private Time createdAt;
    @Enumerated(EnumType.STRING)
    public enum UserRole {ADMIN, TEACHER, STUDENT};

}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

//CREATE TABLE students (
//        id             BIGINT AUTO_INCREMENT PRIMARY KEY,
//        user_id        BIGINT NOT NULL UNIQUE,
//        class_group_id BIGINT,
//        CONSTRAINT fk_students_user
//        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
//CONSTRAINT fk_students_class
//FOREIGN KEY (class_group_id) REFERENCES class_groups(id) ON DELETE SET NULL
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    private Long classGroupId;
}

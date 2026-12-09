package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

//CREATE TABLE class_groups (
//        id         BIGINT AUTO_INCREMENT PRIMARY KEY,
//        name       VARCHAR(150) NOT NULL,
//teacher_id BIGINT,
//CONSTRAINT fk_class_groups_teacher
//FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
@Entity
@Table(name = "class_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClassGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "name", nullable = false)
    private String name;
    @OneToOne @JoinColumn(name = "id", nullable = false)
    private Long teacherId;
}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

//CREATE TABLE question_types (
//        id    BIGINT AUTO_INCREMENT PRIMARY KEY,
//        code  VARCHAR(32) NOT NULL UNIQUE,
//label VARCHAR(100) NOT NULL
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
//
//INSERT INTO question_types (code, label) VALUES
//    ('SINGLE_CHOICE', 'Single choice'),
//            ('MULTIPLE_CHOICE', 'Multiple choice'),
//            ('TEXT', 'Text'),
//            ('RATING', 'Rating');


@Entity
@Table(name = "question_types")
@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @OneToMany(mappedBy = "questionTypeId")
    private Long id;

    @Column(name = "code", nullable = false, length = 32, unique = true)
    private String code;

    @Column(name = "label", nullable = false, length = 100)
    private String label;

}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "question_types")
@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "code", nullable = false, unique = true, length = 32)
    private String code;

    @Setter
    @Column(name = "label", nullable = false, length = 100)
    private String label;
}

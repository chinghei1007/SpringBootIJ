package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

//CREATE TABLE question_options (
//        id           BIGINT AUTO_INCREMENT PRIMARY KEY,
//        question_id  BIGINT NOT NULL,
//        option_text  VARCHAR(255) NOT NULL,
//option_value VARCHAR(255) NOT NULL,
//CONSTRAINT fk_options_question
//FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

@Entity
@Table(name = "question_options")
@Getter @Setter @Builder @AllArgsConstructor @NoArgsConstructor
public class QuestionOption {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "option_text", nullable = false)
    private String optionText;

    @Column(name = "option_value", nullable = false)
    private String optionValue;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

}

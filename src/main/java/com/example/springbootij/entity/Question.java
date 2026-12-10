package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

//CREATE TABLE questions (
//        id               BIGINT AUTO_INCREMENT PRIMARY KEY,
//        questionnaire_id BIGINT NOT NULL,
//        question_text    TEXT NOT NULL,
//        question_type_id BIGINT NOT NULL,
//        order_index      INT NOT NULL DEFAULT 0,
//        CONSTRAINT fk_questions_questionnaire
//        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE,
//CONSTRAINT fk_questions_type
//FOREIGN KEY (question_type_id) REFERENCES question_types(id)
//        ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
//
//CREATE INDEX idx_questions_questionnaire ON questions(questionnaire_id);

@Entity
@Table(name = "questions")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)  private Long id;

    @Setter @Column(columnDefinition = "TEXT") private String questionText;

    @Setter @Column(nullable = false) @JoinColumn(name = "question_type_id")
    private QuestionType questionType;

    @Setter private Integer orderIndex;

    @Setter @ManyToOne @JoinColumn(name="questionnaire_id") private Questionnaire questionnaire;

    @Setter @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionOption> options = new ArrayList<>();
}

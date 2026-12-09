package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

//CREATE TABLE questions (
//        id BIGINT AUTO_INCREMENT PRIMARY KEY,
//        questionnaire_id BIGINT NOT NULL,
//        question_text TEXT NOT NULL,
//        question_type ENUM('SINGLE_CHOICE','MULTIPLE_CHOICE','TEXT','RATING') NOT NULL,
//order_index INT NOT NULL DEFAULT 0,
//CONSTRAINT fk_questions_questionnaire FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
//
//CREATE INDEX idx_questions_questionnaire ON questions(questionnaire_id);

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {
    @Id @GeneratedValue (strategy = GenerationType.IDENTITY)  private Long id;

    @Column(columnDefinition = "TEXT") private String questionText;

    @Enumerated(EnumType.STRING) private QuestionType questionType;

    private Integer orderIndex;

    @ManyToOne @JoinColumn(name="questionnaire_id") private Questionnaire questionnaire;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionOption> options = new ArrayList<>();
}

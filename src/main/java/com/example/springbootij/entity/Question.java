package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_type_id", nullable = false)
    private QuestionType questionType;

    @Setter
    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questionnaire_id", nullable = false)
    private Questionnaire questionnaire;

    @Builder.Default
    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionAuthor> authors = new ArrayList<>();

    public void addAuthor(QuestionAuthor author) {
        authors.add(author);
        author.setQuestion(this);
    }

    public QuestionAuthor addAuthor(User user, AuthorshipRole role) {
        QuestionAuthor authorship = QuestionAuthor.builder()
                .author(user)
                .role(role)
                .build();
        addAuthor(authorship);
        return authorship;
    }
    // Shared option groups have their own lifecycle and may be used by many questions.
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_group_id")
    private OptionGroup optionGroup;
}

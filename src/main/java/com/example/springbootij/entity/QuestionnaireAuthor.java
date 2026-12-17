package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "questionnaire_authors")
@IdClass(QuestionnaireAuthorId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionnaireAuthor {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "questionnaire_id", nullable = false)
    private Questionnaire questionnaire;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_user_id", nullable = false)
    private User author;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "author_role", nullable = false)
    private AuthorshipRole role = AuthorshipRole.AUTHOR;
}
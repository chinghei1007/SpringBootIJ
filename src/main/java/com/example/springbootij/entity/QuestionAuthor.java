package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "question_authors")
@IdClass(QuestionAuthorId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class QuestionAuthor {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_user_id", nullable = false)
    private User author;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "author_role", nullable = false)
    private AuthorshipRole role = AuthorshipRole.AUTHOR;
}
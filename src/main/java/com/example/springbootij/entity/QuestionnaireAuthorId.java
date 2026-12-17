package com.example.springbootij.entity;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class QuestionnaireAuthorId implements Serializable {
    private Long questionnaire;
    private Long author;
}
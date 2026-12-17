package com.example.springbootij.entity;

import lombok.*;
import java.io.Serializable;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class QuestionAuthorId implements Serializable {
    private Long question;
    private Long author;
}
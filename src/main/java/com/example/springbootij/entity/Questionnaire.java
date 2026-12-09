package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questionnaires")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Questionnaire {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)  private long id;
    private String title;
    private String description;
    @ManyToOne @JoinColumn(name = "teacher_id") private Teacher teacher;
    @OneToMany(mappedBy = "questionnaire", cascade = CascadeType.ALL, orphanRemoval = true) @OrderBy("orderIndex ASC")
    private List<Question> questions = new ArrayList<>();
}

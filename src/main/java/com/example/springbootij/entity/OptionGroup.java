package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "option_groups")
@Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class OptionGroup {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Column(nullable = false, length = 150)
    private String name;

    @Builder.Default
    @OneToMany(mappedBy = "optionGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionOption> options = new ArrayList<>();

    public void addOption(QuestionOption option) {
        options.add(option);
        option.setOptionGroup(this);
    }

    public void removeOption(QuestionOption option) {
        if (options.remove(option)) {
            option.setOptionGroup(null);
        }
    }
}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Department {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "department_id", nullable = false, unique = true, length = 100)
    private String departmentId;

    @Column(name = "department_label", nullable = false, length = 150)
    private String departmentLabel;

    @Builder.Default
    @ManyToMany(mappedBy = "departments")
    private List<Teacher> teachers = new ArrayList<>(); // One thing that can the department includes students?
}

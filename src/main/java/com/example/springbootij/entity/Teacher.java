package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

//CREATE TABLE teachers (
//        id         BIGINT AUTO_INCREMENT PRIMARY KEY,
//        user_id    BIGINT NOT NULL UNIQUE,
//        department VARCHAR(150),
//CONSTRAINT fk_teachers_user
//FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
//) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

@Entity
@Table(name = "teachers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Teacher{
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @OneToOne(mappedBy = "teacher_id")
    private Teacher teacher;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_Id",nullable = false)
    private User user;

    @ManyToMany(mappedBy = "department_id")
    @JoinTable(name = "teacher_department", joinColumns = @JoinColumn(name = "teacher_id"), inverseJoinColumns =  @JoinColumn(name = "department_id"))
    private List<Department> department = new ArrayList<>();
}

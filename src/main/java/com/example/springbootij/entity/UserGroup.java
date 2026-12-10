package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_groups")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserGroup {
    public enum GroupType { GENERAL, CLASS, TEACHER }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "group_type", nullable = false)
    private GroupType groupType = GroupType.GENERAL;

    @Builder.Default
    @OneToMany(mappedBy = "group")
    private List<UserGroupMembership> memberships = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "classGroup")
//  Group of students
    private List<Student> students = new ArrayList<>();
}

package com.example.springbootij.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_group_memberships")
@IdClass(UserGroupMembershipId.class)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserGroupMembership {
    public enum MembershipRole { MEMBER, STUDENT, TEACHER, TEACHING_ASSISTANT }

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private UserGroup group;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "membership_role", nullable = false)
    private MembershipRole role = MembershipRole.MEMBER;
}

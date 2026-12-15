package com.example.springbootij.repository;

import com.example.springbootij.dto.MembershipSummary;
import com.example.springbootij.entity.UserGroupMembership;
import com.example.springbootij.entity.UserGroupMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface UserGroupMembershipRepository
        extends JpaRepository<UserGroupMembership, UserGroupMembershipId> {
    List<UserGroupMembership> findByUser_Id(Long userId);
    List<UserGroupMembership> findByGroup_Id(Long groupId);
    List<UserGroupMembership> findByRole(UserGroupMembership.MembershipRole role);
    List<UserGroupMembership> findByGroup_IdAndRoleIn(Long groupId, Collection<UserGroupMembership.MembershipRole> roles);

    @Query("""
            select new com.example.springbootij.dto.MembershipSummary(m.group.name, m.user.username, m.role)
            from UserGroupMembership m
            where m.group.id = :groupId
            """)
    List<MembershipSummary> findSummariesByGroupId(@Param("groupId") Long groupId);
}
package com.example.springbootij.repository;

import com.example.springbootij.dto.MembershipSummary;
import com.example.springbootij.entity.UserGroupMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserGroupMembershipRepository extends JpaRepository<UserGroupMembershipRepository, UserGroupMembershipId> {
    List<UserGroupMembershipRepository> findByUser_id(String userId);
    List<UserGroupMembershipRepository> findByUserGroup_id(String userGroupId);
    List<UserGroupMembershipRepository> findByMembershipRole(String membershipRole);
    @Query("""
        select new com.example.springbootij.dto.MembershipSummary(m.group.name, m.user.username, m.role)
        from UserGroupMembership m
        where m.group.id = :groupId
        """)
    List<MembershipSummary> findSummariesByGroupId(@Param("groupId") Long groupId);

} // Let's say userghroupmembership itself invludes usergroup user and memershiprole all at the same time, how do i acutlaly fetch any information, and how can i control how much to fetch or to show

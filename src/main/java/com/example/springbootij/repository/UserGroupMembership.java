package com.example.springbootij.repository;

import com.example.springbootij.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserGroupMembership extends JpaRepository<UserGroupMembership, Long> {
    List<UserGroup> findByUser(String username);
    List<UserGroup> findByUserGroup(String userGroup);
    List<UserGroup> findByMembershipRole(String membershipRole);

} // Let's say userghroupmembership itself invludes usergroup user and memershiprole all at the same time, how do i acutlaly fetch any information, and how can i control how much to fetch or to show

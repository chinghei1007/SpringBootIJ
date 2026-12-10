package com.example.springbootij.repository;

import com.example.springbootij.entity.UserGroup;
import com.example.springbootij.entity.UserGroupMembership;
import com.example.springbootij.entity.UserGroupMembershipId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface UserGroupMembershipRepository
        extends JpaRepository<UserGroupMembership, UserGroupMembershipId> {

    List<UserGroupMembership> findByUser_IdAndGroup_GroupTypeAndRoleIn(
            Long userId,
            UserGroup.GroupType groupType,
            Collection<UserGroupMembership.MembershipRole> roles);
}

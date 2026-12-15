package com.example.springbootij.repository;

import com.example.springbootij.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {
    List<UserGroup> findByGroupType(UserGroup.GroupType groupType);
    List<UserGroup> findByMemberships_User_Id(Long userId);
    Optional<UserGroup> findByStudents_Id(Long studentId);
}

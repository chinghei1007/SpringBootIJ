package com.example.springbootij.repository;

import com.example.springbootij.entity.Student;
import com.example.springbootij.entity.UserGroup;
import com.example.springbootij.entity.UserGroupMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserGroupRepository extends JpaRepository<UserGroup, Long> {
    List<UserGroup> findById(String username);
    List<UserGroup> findByGroupType(UserGroup.GroupType groupType);
    List<UserGroup> findByUserMembership(UserGroupMembership userGroupMembership);
    List<UserGroup> findByClassGroup(Student student); //I think that there is a mismatch where i find the usergroup through classgroup.... is that sensible?
    List<UserGroup> deleteById(String username);
    List<UserGroup> deleteByGroupType(UserGroup.GroupType groupType);
    List<UserGroup> deleteByUserMembership(UserGroupMembership userGroupMembership);
    List<UserGroup> deleteByClassGroup(Student student);
}

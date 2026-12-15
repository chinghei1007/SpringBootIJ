package com.example.springbootij.repository;

import com.example.springbootij.entity.Student;
import com.example.springbootij.entity.UserGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser_Id(Long userId);
    List<Student> findByClassGroup_Id(Long classGroupId);
    List<Student> findByClassGroup(UserGroup classGroup);
}

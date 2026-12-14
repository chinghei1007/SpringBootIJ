package com.example.springbootij.repository;

import com.example.springbootij.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByClassGroup_Id(String classGroupId);
    List<Student> findByClassGroup(Long classGroupName);
    Optional<Student> deleteByClassGroup_Id(String classGroupId);
    List<Student> deleteByClassGroup(Long classGroupName);
}

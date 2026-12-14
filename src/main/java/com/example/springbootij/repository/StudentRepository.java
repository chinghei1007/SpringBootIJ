package com.example.springbootij.repository;

import com.example.springbootij.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByClassGroup_Id(Long classGroupId);
    List<Student> findByClassGroup(Long classGroupName);
    List<Student> deleteByClassGroup_Id(Long classGroupId);
    List<Student> deleteByClassGroup(Long classGroupName);
}

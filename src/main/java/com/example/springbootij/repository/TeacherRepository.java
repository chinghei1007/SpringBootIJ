package com.example.springbootij.repository;

import com.example.springbootij.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUser_Id(Long userId);
    List<Teacher> findByDepartments_Id(Long departmentId);
    boolean existsByUser_Id(Long userId);
    boolean existsByDepartments_Id(Long departmentId);
}

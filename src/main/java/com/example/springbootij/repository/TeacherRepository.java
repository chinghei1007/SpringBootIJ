package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import com.example.springbootij.entity.Teacher;
import com.example.springbootij.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUser_Id(Long userId);
    List<Teacher> findByDepartments_Id(String departmentId);
    Optional<Teacher> deleteById(String id);
    List<Teacher> deleteByDepartments_Id(String departmentId);
    Optional<Teacher> existByUser_Id(Long userId);
    List<Teacher> existByDepartments_Id(String departmentId);
}

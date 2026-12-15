package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByDepartmentId(String departmentId);
    List<Department> findByDepartmentLabel(String departmentLabel);
    List<Department> findByDepartmentLabelContaining(String departmentLabel);
    List<Department> findDistinctByTeachers_Id(Long teacherId);
    boolean existsByDepartmentId(String departmentId);
    boolean existsByDepartmentLabel(String departmentLabel);
    boolean existsByDepartmentLabelContaining(String departmentLabel);
}

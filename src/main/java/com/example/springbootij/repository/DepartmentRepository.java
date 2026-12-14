package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByDepartmentId(String departmentId);
    List<Department> findByDepartmentLabel(String departmentLabel);
    List<Department> findByDepartmentLabelContaining(String departmentLabel);
    List<Department> findByTeacher(String teacher); //the list of teacher - should i wrap another list?
    List<Department> findByStudent(String student); //same for student
    List<Department> deleteByDepartmentId(String id);
    Optional<Department> deleteByDepartmentLabel(String id);
    List<Department> deleteByTeacher(String teacher);
    List<Department> deleteByStudent(String student);
    List<Department> existByDepartmentId(String departmentId);
    List<Department> existByDepartmentLabel(String departmentLabel);
    List<Department> existByDepartmentLabelContaining(String departmentLabel);
} //in lesson 11, i saw that the step about "finding teacher through deartment" how do i actually find the teacher through department, or what should be the naming convention for that, findTeacherByDepartmentId?

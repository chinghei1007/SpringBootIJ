package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByDepartmentId(String id);
    List<Department> findByDepartmentLabel(String id);
    List<Department> findByTeacher(String teacher); //the list of teacher - should i wrap another list?
    List<Department> findByStudent(String student); //same for student
    List<Department> deleteByDepartmentId(String id);
    List<Department> deleteByDepartmentLabel(String id);
    List<Department> deleteByTeacher(String teacher);
    List<Department> deleteByStudent(String student);
}

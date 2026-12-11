package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import com.example.springbootij.entity.Teacher;
import com.example.springbootij.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    List<Teacher> findByUser(User user);
    List<Teacher> findByDepartment(Department department);
    List<Teacher> deleteByUser(User user);
    List<Teacher> deleteByDepartment(Department department);
}

package com.example.springbootij.repository;

import com.example.springbootij.entity.Department;
import com.example.springbootij.entity.Teacher;
import com.example.springbootij.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    List<Teacher> findById(String id); //I saw the batch 3 answer for the teacher and saw Optional, and that a bit different convention like findByUser_Id and would like a explanation later for this matter. let's say at the same time, finding a question trhough questionnaire where that question can be empty, and at the same time, if find through questiontext, it could be having many results, so is it List or Optional or both? or there should be a check if the question exist or not at the first hand (using Boolean) then fetch the question, making that a two-steo query
    List<Teacher> findByUser(User user);
    List<Teacher> findByDepartment(Department department);
    List<Teacher> deleteById(String id);
    List<Teacher> deleteByUser(User user);
    List<Teacher> deleteByDepartment(Department department);
}

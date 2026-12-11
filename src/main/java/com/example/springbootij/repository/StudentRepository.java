package com.example.springbootij.repository;

import com.example.springbootij.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findById(String id); //If i find the student(s) then should it allow for a list reply?
    List<Student> findByClassGroup(Long classGroupName); //If i find the student(s) then should it allow for a list reply?
    List<Student> deleteById(String id); //If i find the student(s) then should it allow for a list reply?
    List<Student> deleteByClassGroup(Long classGroupName);
}

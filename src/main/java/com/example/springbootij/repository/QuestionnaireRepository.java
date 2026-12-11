package com.example.springbootij.repository;

import com.example.springbootij.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {
    List<Questionnaire> findById(String id);
    List<Questionnaire> findByTeacherId(Long teacherId);
    List<Questionnaire> findByTitleContaining(String keyword);
    List<Questionnaire> findByCreatedAt(LocalDateTime createdAt);
    List<Questionnaire> deleteById(String id);
    List<Questionnaire> deleteByTeacherId(Long teacherId);
    List<Questionnaire> deleteByTitleContaining(String keyword);
    List<Questionnaire> deleteByCreatedAt(LocalDateTime createdAt);
}

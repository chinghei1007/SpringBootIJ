package com.example.springbootij.repository;

import com.example.springbootij.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionnaireRepository extends JpaRepository<Questionnaire, Long> {
    List<Questionnaire> findByTeacherId(Long teacherId);
    List<Questionnaire> findByTitleContaining(String keyword);
}

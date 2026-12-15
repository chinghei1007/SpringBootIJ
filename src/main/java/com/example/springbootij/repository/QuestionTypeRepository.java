package com.example.springbootij.repository;

import com.example.springbootij.entity.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuestionTypeRepository extends JpaRepository<QuestionType, Long> {
    Optional<QuestionType> findByCode(String code);
    boolean existsByCode(String code);
}

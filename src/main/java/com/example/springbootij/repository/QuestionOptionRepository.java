package com.example.springbootij.repository;

import com.example.springbootij.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {
    List<QuestionOption> findByOptionGroup_Id(Long optionGroupId);
}

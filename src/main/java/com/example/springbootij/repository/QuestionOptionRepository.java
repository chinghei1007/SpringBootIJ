package com.example.springbootij.repository;

import com.example.springbootij.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {
    List<QuestionOption> findById(String id); //I'm thinking if the question option has a optionGroup definition? then how would the schema change - you can directly apply the changes
    List<QuestionOption> deleteById(String id);
}

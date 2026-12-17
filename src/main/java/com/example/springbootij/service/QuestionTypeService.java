package com.example.springbootij.service;

import com.example.springbootij.entity.QuestionType;
import com.example.springbootij.repository.QuestionTypeRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class QuestionTypeService {
    private final QuestionTypeRepository questionTypeRepository;

    public QuestionTypeService(QuestionTypeRepository questionTypeRepository) {
        this.questionTypeRepository = questionTypeRepository;
    }

    public String getLabelByCode(String code) {
        QuestionType questionType = questionTypeRepository.findByCode(code)
                .orElseThrow(()-> new EntityNotFoundException("Unknown question type: " + code));
                return questionType.getLabel();
    }
}

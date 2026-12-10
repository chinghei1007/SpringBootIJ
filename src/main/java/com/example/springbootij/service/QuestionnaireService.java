package com.example.springbootij.service;

import com.example.springbootij.repository.QuestionnaireRepository;

public class QuestionnaireService {
    private final QuestionnaireRepository questionnaireRepository;

    public QuestionnaireService(QuestionnaireRepository questionnaireRepository) {
        this.questionnaireRepository = questionnaireRepository;
    }
}

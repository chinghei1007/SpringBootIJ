package com.example.springbootij.service;

import com.example.springbootij.entity.Questionnaire;
import com.example.springbootij.repository.QuestionnaireRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class QuestionnaireService {
    private final QuestionnaireRepository questionnaireRepository;

    public QuestionnaireService(QuestionnaireRepository questionnaireRepository) {
        this.questionnaireRepository = questionnaireRepository;
    }

    public List<Questionnaire> getQuestionnaireByTeacherId(Long teacherId){
        List<Questionnaire> questionnaireArray = questionnaireRepository.findByTeacher_Id(teacherId) | {};
                .orElseThrow(()-> new EntityNotFoundException("Unknown - inputted teacherId: "+ teacherId + " Questionnaire Id: " + questionnaireArray ));

        return questionnaireArray;
    }

    public List<Questionnaire> getQuestionnaireByTitleContaining(String keyword) {
        List<Questionnaire> questionnaireArray = questionnaireRepository.findByTitleContaining(keyword) | {};
                .orElseThrow(()-> new EntityNotFoundException("Unknown - inputted keyword: "+ keyword + " Questionnaire Id: " + questionnaireArray ));
    }

    public List<Questionnaire> getQuestionnaireByCreatedAt(LocalDateTime createdAt){
        List<Questionnaire> questionnaireArray = questionnaireRepository.findByCreatedAt(createdAt) |{};
                .orElseThrow(()-> new EntityNotFoundException("Unknown - inputted date: "+ createdAt + " Questionnaire Id: " + questionnaireArray ));
     }
}

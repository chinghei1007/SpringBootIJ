package com.example.springbootij.service;

import com.example.springbootij.entity.Questionnaire;
import com.example.springbootij.entity.Teacher;
import com.example.springbootij.repository.QuestionnaireRepository;
import com.example.springbootij.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionnaireService {
    private final QuestionnaireRepository questionnaireRepository;

    public QuestionnaireService(QuestionnaireRepository questionnaireRepository) {
        this.questionnaireRepository = questionnaireRepository;
    }

    public List<Questionnaire> getQuestionnaireByTeacherId(long teacherId){
        // I think it is missing the teacherid validation? is there a helper function for that, or no need for helper function at all for cleaness
        // like the version 2 below that you suggest inside of the roadmap

        return questionnaireRepository.findByTeacher_Id(teacherId);
    }
    public String getTitleById(long questionnaireId){
        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new EntityNotFoundException(
                "Questionnaire not found: " + questionnaireId
        ));
        return questionnaire.getTitle();
    }

    public List<Questionnaire> getQuestionnairesByTeacherId(long teacherId){
        if (TeacherRepository.findByUser_Id(teacherId)){
            throw new EntityNotFoundException("Teacher not found: " + teacherId);
        }
        return questionnaireRepository.findByTeacher_Id(teacherId);
    }

    public List<Questionnaire>  createQuestionnaire(Long teacherId, String title, String description){
        if (!teacherId || !title || !description) {
            throw new IllegalArgumentException("Invalid input on either one of the following information - Teacher Id: " + teacherId + " Title: " + title + " Description: " + description);
        }

        Teacher teacher = TeacherRepository.findById(teacherId);
        Questionnaire questionnaire = QuestionnaireRepository.create(teacherId, title, description);
        return questionnaireRepository.findByTeacher_Id(teacherId);
    }

    public List<Questionnaire>  updateQuestionnaire(Long questionnaireId, String title, String description){
        //todo - make multiple helper function for the if else statement like the one existQuestionnaireById

    }

    private List<Questionnaire> existsQuestionnaireById(Long questionnaireId){
        if (questionnaireId == null){throw new EntityNotFoundException("Questionnaire id is null");}
        return QuestionnaireRepository.findById(questionnaireId);
    }
}

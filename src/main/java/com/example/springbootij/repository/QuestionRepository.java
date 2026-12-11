package com.example.springbootij.repository;

import com.example.springbootij.entity.Question;
import com.example.springbootij.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findById(Question question);
    List<Question> findByQuestionText(String questionText);
    List<Question> findByQuestionTextContaining(String questionText);
    List<Question> findByQuestionType(String questionType);
    List<Question> findByQuestionIndex(String questionIndex);
    List<Question> findByQuestionnaire(Questionnaire questionnaire);
    List<Question> findByOptionType(String optionType); //In my memory there is no such thing as a optiontype (which is the same thing marked as a optionGroup that i want to apply on question option repository)
    List<Question> deleteById(Question question);
    List<Question> deleteByQuestionText(String questionText);
    List<Question> deleteByQuestionType(String questionType);
    List<Question> deleteByQuestionIndex(String questionIndex);
    List<Question> deleteByQuestionnaire(Questionnaire questionnaire);
    List<Question> deleteByOptionType(String optionType);
}

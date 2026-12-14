package com.example.springbootij.repository;

import com.example.springbootij.entity.Question;
import com.example.springbootij.entity.QuestionType;
import com.example.springbootij.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    Optional<Question> findById(Question question);
    List<Question> findByIdContaining(Question question);
    Optional<Question> findByQuestionText(String questionText);
    List<Question> findByQuestionTextContaining(String questionText);
    List<Question> findByQuestionType(QuestionType questionType);
    List<Question> findByQuestionnaire(Questionnaire questionnaire);
    List<Question> findByOptionType(String optionType); //In my memory there is no such thing as a optiontype (which is the same thing marked as a optionGroup that i want to apply on question option repository)
    Optional<Question> deleteById(Question question);
    List<Question> deleteByQuestionTextContaining(String questionText);
    Optional<Question> deleteByQuestionText(String questionText);
    List<Question> deleteByQuestionType(QuestionType questionType);
    List<Question> deleteByQuestionnaire(Questionnaire questionnaire);
    List<Question> deleteByOptionType(String optionType);
    Optional<Question> existsById(Question question);
    Optional<Question> existsByQuestionType(QuestionType questionType);
    Optional<Question> existsByQuestionnaire(Questionnaire questionnaire);
}

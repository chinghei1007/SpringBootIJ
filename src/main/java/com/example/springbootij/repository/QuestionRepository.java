package com.example.springbootij.repository;

import com.example.springbootij.entity.Question;
import com.example.springbootij.entity.QuestionType;
import com.example.springbootij.entity.Questionnaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByQuestionText(String questionText);
    List<Question> findByQuestionTextContaining(String keyword);
    List<Question> findByQuestionType(QuestionType questionType);
    List<Question> findByQuestionnaire(Questionnaire questionnaire);
    List<Question> findByQuestionnaire_Id(Long questionnaireId);
    List<Question> findByOptionGroup_Id(Long optionGroupId);
    boolean existsByQuestionType(QuestionType questionType);
    boolean existsByQuestionnaire(Questionnaire questionnaire);
    List<Question> findByAuthors_Author_UserId(String userId);

}

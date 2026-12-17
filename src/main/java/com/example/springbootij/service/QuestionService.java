package com.example.springbootij.service;

import com.example.springbootij.entity.Question;
import com.example.springbootij.repository.QuestionRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;


//public interface QuestionRepository extends JpaRepository<Question, Long> {
//    List<Question> findByQuestionText(String questionText);
//    List<Question> findByQuestionTextContaining(String keyword);
//    List<Question> findByQuestionType(QuestionType questionType);
//    List<Question> findByQuestionnaire(Questionnaire questionnaire);
//    List<Question> findByQuestionnaire_Id(Long questionnaireId);
//    List<Question> findByOptionGroup_Id(Long optionGroupId);
//    boolean existsByQuestionType(QuestionType questionType);
//    boolean existsByQuestionnaire(Questionnaire questionnaire);
//}
@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<Question> getQueestionByText(String questionText) {
        return questionRepository.findByQuestionText(questionText);
    }

    public List<Question> getQuestionsByUserId(String userId) {
        return questionRepository.findByAuthors_Author_UserId(userId);
    }
}

package com.example.springbootij.service;

import com.example.springbootij.entity.Question;
import com.example.springbootij.repository.QuestionRepository;
import com.example.springbootij.repository.UserRepository;
import jakarta.persistence.EntityExistsException;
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
    List<Question> getQuestionByText(String questionText){
        // let's say i want to merge - if that questionText does not return anything, then find through containing function
        // or i should just make two functions outside so that it can handle - find only whole, find containing, or for whatever reason, want both through if else (automatically finding for containing if whole does not exist)
        return questionRepository.findByQuestionText(questionText);
    }

    List<Question> getQuestionByUserId(long userId){
        if (!UserService.findByUserId(userId)) {
            throw new EntityExistsException("User not found");
        }
        return questionRepository.findByUserId(userId)
    }
}


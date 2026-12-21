package com.example.springbootij.service;

import com.example.springbootij.entity.Question;
import com.example.springbootij.entity.Questionnaire;
import com.example.springbootij.entity.Teacher;
import com.example.springbootij.repository.QuestionnaireRepository;
import com.example.springbootij.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.Transient;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class QuestionnaireService {
    private final QuestionnaireRepository questionnaireRepository;
    private final TeacherRepository teacherRepository;

    public QuestionnaireService(QuestionnaireRepository questionnaireRepository, TeacherRepository teacherRepository) {
        this.questionnaireRepository = questionnaireRepository;
        this.teacherRepository = teacherRepository;
    }

    public List<Questionnaire> getQuestionnaireByTeacherId(Long teacherId){
        // I think it is missing the teacherid validation? is there a helper function for that, or no need for helper function at all for cleaness
        // like the version 2 below that you suggest inside of the roadmap

        return questionnaireRepository.findByTeacher_Id(teacherId);
    }
    public String getTitleById(Long questionnaireId){
        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new EntityNotFoundException(
                "Questionnaire not found: " + questionnaireId
        ));
        return questionnaire.getTitle();
    }

    public List<Questionnaire> getQuestionnairesByTeacherId(Long teacherId){
        if (teacherId == null || !teacherRepository.existsById(teacherId)){
            throw new EntityNotFoundException("Teacher not found: " + teacherId);
        }
        return questionnaireRepository.findByTeacher_Id(teacherId);
    }

    @Transactional
    public Questionnaire createQuestionnaire(Long teacherId, String title, String description){
        if (teacherId == null || title == null || title.isBlank()){
            throw new IllegalArgumentException("teacherId and title are required");
        }

        Teacher teacher = teacherRepository.findById(teacherId).orElseThrow(() -> new EntityNotFoundException("Teacher not found: " + teacherId));

        Questionnaire questionnaire = Questionnaire.builder()
                .title(title)
                .description(description)
                .teacher(teacher)
                .build();
        return questionnaireRepository.save(questionnaire);
    }
//    public List<Questionnaire>  createQuestionnaire(Long teacherId, String title, String description){
//        if (teacherId == null || title == null || description == null) {
//            throw new IllegalArgumentException("Invalid input on either one of the following information - Teacher Id: " + teacherId + " Title: " + title + " Description: " + description);
//        }
//
//        Teacher teacher = TeacherRepository.findByUser_Id(teacherId);
//        Questionnaire questionnaire = QuestionnaireRepository.save(teacherId, title, description);
//        return questionnaireRepository.findByTeacher_Id(teacherId);
//    }
    @Transactional
    public Questionnaire updateQuestionnaireMetadata(Long  questionnaireId, String title, String description){
        if (questionnaireId == null || title == null || title.isBlank()){
            throw new IllegalArgumentException("questionnaireId and title are required");
        }

        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId).orElseThrow(() -> new EntityNotFoundException("Questionnaire not found: " + questionnaireId));

        questionnaire.setTitle(title);
        questionnaire.setDescription(description);

        return questionnaireRepository.save(questionnaire);
    }

    @Transactional
    public Questionnaire replaceQuestionnaireQuestions(
            Long questionnaireId, List<Question> incomingQuestions) {

        if (questionnaireId == null || incomingQuestions == null) {
            throw new IllegalArgumentException("questionnaireId and questions are required");
        }

        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Questionnaire not found: " + questionnaireId));

        Map<Long, Question> currentById = new HashMap<>();
        for (Question current : questionnaire.getQuestions()) {
            currentById.put(current.getId(), current);
        }

        List<Question> finalQuestions = new ArrayList<>();
        Set<Long> seenIds = new HashSet<>();

        for (int i = 0; i < incomingQuestions.size(); i++) {
            Question incoming = incomingQuestions.get(i);

            if (incoming == null) {
                throw new IllegalArgumentException("Question cannot be null");
            }

            Question target;

            if (incoming.getId() == null) {
                target = incoming;
            } else {
                if (!seenIds.add(incoming.getId())) {
                    throw new IllegalArgumentException(
                            "Duplicate question id: " + incoming.getId());
                }

                target = currentById.get(incoming.getId());

                if (target == null) {
                    throw new IllegalArgumentException(
                            "Question does not belong to this questionnaire: "
                                    + incoming.getId());
                }

                target.setQuestionText(incoming.getQuestionText());
                target.setQuestionType(incoming.getQuestionType());
                target.setOptionGroup(incoming.getOptionGroup());
            }

            target.setOrderIndex(i);
            finalQuestions.add(target);
        }

        questionnaire.getQuestions().clear();
        for (Question question : finalQuestions) {
            questionnaire.addQuestion(question);
        }

        return questionnaireRepository.save(questionnaire);
    }
//    public Questionnaire replaceQuestionnaireQuestions(Long questionnaireId, List<Question> replacementQuestionIdList){
//        if (questionnaireId == null || replacementQuestionIdList == null ){
//            throw new IllegalArgumentException("questionnaireId and replacementQuestionIdList are required");
//        }
//        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId).orElseThrow(() -> new EntityNotFoundException("Questionnaire not found: " + questionnaireId));
//
//        List<Question> replacement = new ArrayList<>(replacementQuestionIdList);
//
//        for (Question question : replacementQuestionIdList){
//            if (question == null || question.getId() != null){
//                throw new IllegalArgumentException("Replacement question must be Questions that does not exist");
//
//            }
//        }
//
//        questionnaire.getQuestions().clear();
//        for (int i = 0; i < replacements.size(); i++) {
//            Question question = replacements.get(i);
//            question.setOrderIndex(i);
//            questionnaire.addQuestion(question);
//        }
//
//        return questionnaireRepository.save(questionnaire);
//
//    }

    @Transactional
    public Questionnaire upsertQuestionnaireQuestions(
            Long questionnaireId, List<Question> incomingQuestions) {

        if (questionnaireId == null || incomingQuestions == null) {
            throw new IllegalArgumentException("questionnaireId and questions are required");
        }

        Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Questionnaire not found: " + questionnaireId));

        Map<Long, Question> existingById = new HashMap<>();
        for (Question existing : questionnaire.getQuestions()) {
            existingById.put(existing.getId(), existing);
        }

        for (Question incoming : incomingQuestions) {
            if (incoming == null) {
                throw new IllegalArgumentException("Question cannot be null");
            }

            if (incoming.getId() == null) {
                questionnaire.addQuestion(incoming);
                continue;
            }

            Question existing = existingById.get(incoming.getId());
            if (existing == null) {
                throw new IllegalArgumentException(
                        "Question does not belong to this questionnaire: " + incoming.getId());
            }

            existing.setQuestionText(incoming.getQuestionText());
            existing.setQuestionType(incoming.getQuestionType());
            existing.setOrderIndex(incoming.getOrderIndex());
            existing.setOptionGroup(incoming.getOptionGroup());
        }

        return questionnaireRepository.save(questionnaire);
    }

    private boolean existsQuestionnaireById(Long questionnaireId){
        if (questionnaireId == null){throw new EntityNotFoundException("Questionnaire id is null");}
        return questionnaireRepository.existsById(questionnaireId);
    }
}

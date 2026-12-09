package com.example.springbootij.entity;

import jakarta.persistence.Table;

@Table(name = "question_type")
public class QuestionType {
    public enum questionType { SINGLE_CHOICE, MULTIPLE_CHOICE, TEXT, RATING }
}

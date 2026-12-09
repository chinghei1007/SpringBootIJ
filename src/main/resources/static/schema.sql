-- Fresh-database reference schema; this is not a migration for existing data.
-- Run deliberately against a new database only after reviewing the entity mappings.

CREATE DATABASE IF NOT EXISTS school_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE school_db;

-- ─────────────────────────────────────────────────────────────
-- 1. users  (identity for everyone: admin, teacher, student)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          ENUM('ADMIN','TEACHER','STUDENT') NOT NULL,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 2. teachers  (1:1 extension of users)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE teachers (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id    BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_teachers_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- A department has a numeric primary key and a separate human-facing code.
CREATE TABLE departments (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id    VARCHAR(100) NOT NULL UNIQUE,
    department_label VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- A teacher may belong to multiple departments and vice versa.
CREATE TABLE teacher_department (
    teacher_id    BIGINT NOT NULL,
    department_id BIGINT NOT NULL,
    PRIMARY KEY (teacher_id, department_id),
    CONSTRAINT fk_teacher_department_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE,
    CONSTRAINT fk_teacher_department_department
        FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 3. class_groups  (a class, led by a teacher)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE class_groups (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    teacher_id BIGINT,
    CONSTRAINT fk_class_groups_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 4. students  (1:1 extension of users, belongs to a class)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE students (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT NOT NULL UNIQUE,
    class_group_id BIGINT,
    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_students_class
        FOREIGN KEY (class_group_id) REFERENCES class_groups(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 5. questionnaires  (created by a teacher)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE questionnaires (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    teacher_id  BIGINT NOT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_questionnaires_teacher
        FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_questionnaires_teacher ON questionnaires(teacher_id);

-- Lookup rows are database data, not Java enum constants. Their ids are
-- generated; use the unique code to find a type without assuming its id.
CREATE TABLE question_types (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    code  VARCHAR(32) NOT NULL UNIQUE,
    label VARCHAR(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO question_types (code, label) VALUES
    ('SINGLE_CHOICE', 'Single choice'),
    ('MULTIPLE_CHOICE', 'Multiple choice'),
    ('TEXT', 'Text'),
    ('RATING', 'Rating');

-- ─────────────────────────────────────────────────────────────
-- 6. questions  (belong to a questionnaire; type discriminates rendering)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE questions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    questionnaire_id BIGINT NOT NULL,
    question_text    TEXT NOT NULL,
    question_type_id BIGINT NOT NULL,
    order_index      INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_questions_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE,
    CONSTRAINT fk_questions_type
        FOREIGN KEY (question_type_id) REFERENCES question_types(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_questions_questionnaire ON questions(questionnaire_id);

-- ─────────────────────────────────────────────────────────────
-- 7. question_options  (only for choice-type questions)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE question_options (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id  BIGINT NOT NULL,
    option_text  VARCHAR(255) NOT NULL,
    option_value VARCHAR(255) NOT NULL,
    CONSTRAINT fk_options_question
        FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_options_question ON question_options(question_id);
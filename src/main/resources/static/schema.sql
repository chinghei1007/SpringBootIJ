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
    user_id       VARCHAR(100) NOT NULL UNIQUE,
    user_label    VARCHAR(150) NOT NULL,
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
-- 3. user_groups (shared model for classes, teacher types and other groups)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE user_groups (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    group_type ENUM('GENERAL','CLASS','TEACHER') NOT NULL DEFAULT 'GENERAL'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 4. students (1:1 extension of users; one required class group)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE students (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id        BIGINT NOT NULL UNIQUE,
    class_group_id BIGINT NOT NULL,
    CONSTRAINT fk_students_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_students_class_group
        FOREIGN KEY (class_group_id) REFERENCES user_groups(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- A user may join many groups; each group may contain many users. Class
-- memberships distinguish teachers and teaching assistants within a class.
-- Student class assignments use students.class_group_id as the source of truth.
-- A TEACHER group can represent a teacher type through its name; its
-- members normally use MEMBER. Membership role is local to a group and
-- is independent of the user's application-wide users.role.
CREATE TABLE user_group_memberships (
    group_id BIGINT NOT NULL,
    user_id  BIGINT NOT NULL,
    membership_role ENUM('MEMBER','STUDENT','TEACHER','TEACHING_ASSISTANT')
        NOT NULL DEFAULT 'MEMBER',
    PRIMARY KEY (group_id, user_id),
    KEY idx_group_memberships_user (user_id, group_id),
    CONSTRAINT fk_group_membership_group
        FOREIGN KEY (group_id) REFERENCES user_groups(id) ON DELETE CASCADE,
    CONSTRAINT fk_group_membership_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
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

CREATE TABLE questionnaire_authors (
    questionnaire_id    BIGINT NOT NULL,
    author_user_id      BIGINT NO NULL,
    author_role         ENUM('AUTHOR', 'COAUTHOR') NOT NULL DEFAULT 'AUTHOR',
    PRIMARY KEY (questionnaire_id, author_user_id),
    KEY idx_questionnaire_authors_user (author_user_id, questionnaire_id),
    CONSTRAINT fk_questionnaire_authors_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utfmb4;
)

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

-- Named option sets can be reused by several questions. A question without
-- choices may leave its option_group_id empty; services must check type rules.
CREATE TABLE option_groups (
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 6. questions  (belong to a questionnaire; type discriminates rendering)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE questions (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    questionnaire_id BIGINT NOT NULL,
    question_text    TEXT NOT NULL,
    question_type_id BIGINT NOT NULL,
    option_group_id  BIGINT,
    order_index      INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_questions_questionnaire
        FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE,
    CONSTRAINT fk_questions_type
        FOREIGN KEY (question_type_id) REFERENCES question_types(id),
    CONSTRAINT fk_questions_option_group
        FOREIGN KEY (option_group_id) REFERENCES option_groups(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_questions_questionnaire ON questions(questionnaire_id);
CREATE INDEX idx_questions_option_group ON questions(option_group_id);

CREATE TABLE question_authors (
    question_id      BIGINT NOT NULL,
    author_user_id   BIGINT NOT NULL,
    author_role      ENUM('AUTHOR','COAUTHOR') NOT NULL DEFAULT 'AUTHOR',
    PRIMARY KEY (question_id, author_user_id),
    KEY idx_question_authors_user (author_user_id, question_id),
    CONSTRAINT fk_question_authors_question
        FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    CONSTRAINT fk_question_authors_user
        FOREIGN KEY (author_user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ─────────────────────────────────────────────────────────────
-- 7. question_options  (owned by reusable option groups)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE question_options (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    option_group_id BIGINT NOT NULL,
    option_text  VARCHAR(255) NOT NULL,
    option_value VARCHAR(255) NOT NULL,
    CONSTRAINT fk_options_group
        FOREIGN KEY (option_group_id) REFERENCES option_groups(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_options_group ON question_options(option_group_id);

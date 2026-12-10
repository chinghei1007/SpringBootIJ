package com.example.springbootij;

import com.example.springbootij.entity.*;
import org.h2.tools.RunScript;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EntitySchemaAlignmentTest {
    @Test
    void entitiesWorkAgainstReferenceSchema() throws Exception {
        String url = "jdbc:h2:mem:alignment_" + UUID.randomUUID().toString().replace("-", "")
                + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

        // H2 accepts the MySQL tables in MySQL mode, but not CREATE DATABASE,
        // USE, or the table ENGINE/CHARSET clauses. Keep the table definitions,
        // constraints and seed data from the actual reference schema.
        String mysqlSql;
        try (var stream = getClass().getResourceAsStream("/static/schema.sql")) {
            if (stream == null) {
                throw new IllegalStateException("Reference schema not found");
            }
            mysqlSql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
        String h2Sql = mysqlSql
                .replaceFirst("(?is)CREATE DATABASE IF NOT EXISTS school_db.*?USE school_db;", "")
                .replaceAll("(?i)\\)\\s*ENGINE=InnoDB\\s+DEFAULT\\s+CHARSET=utf8mb4\\s*;", ");");
        try (var connection = DriverManager.getConnection(url, "sa", "")) {
            RunScript.execute(connection, new StringReader(h2Sql));
        }

        var registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.url", url)
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.hbm2ddl.auto", "validate")
                .build();
        try (SessionFactory factory = metadata(registry).buildMetadata().buildSessionFactory();
             Session session = factory.openSession()) {
            var transaction = session.beginTransaction();
            User teacherUser = new User("teacher", "hash", User.UserRole.TEACHER);
            User assistantUser = new User("assistant", "hash", User.UserRole.TEACHER);
            User studentUser = new User("student", "hash", User.UserRole.STUDENT);
            session.persist(teacherUser);
            session.persist(assistantUser);
            session.persist(studentUser);

            Department math = Department.builder().departmentId("MATH").departmentLabel("Math").build();
            Department science = Department.builder().departmentId("SCI").departmentLabel("Science").build();
            session.persist(math);
            session.persist(science);
            Teacher teacher = Teacher.builder().user(teacherUser).build();
            teacher.getDepartments().add(math);
            teacher.getDepartments().add(science);
            session.persist(teacher);
            Teacher assistant = Teacher.builder().user(assistantUser).build();
            assistant.getDepartments().add(math);
            session.persist(assistant);

            UserGroup classA = UserGroup.builder().name("Class A").groupType(UserGroup.GroupType.CLASS).build();
            UserGroup classB = UserGroup.builder().name("Class B").groupType(UserGroup.GroupType.CLASS).build();
            UserGroup generalGroup = UserGroup.builder().name("General group").build();
            session.persist(classA);
            session.persist(classB);
            session.persist(generalGroup);
            session.persist(UserGroupMembership.builder().user(teacherUser).group(classA)
                    .role(UserGroupMembership.MembershipRole.TEACHER).build());
            session.persist(UserGroupMembership.builder().user(teacherUser).group(classB)
                    .role(UserGroupMembership.MembershipRole.TEACHING_ASSISTANT).build());
            session.persist(UserGroupMembership.builder().user(assistantUser).group(classA)
                    .role(UserGroupMembership.MembershipRole.TEACHING_ASSISTANT).build());
            session.persist(UserGroupMembership.builder().user(assistantUser).group(generalGroup).build());
            Student student = Student.builder().user(studentUser).classGroup(classA).build();
            session.persist(student);

            QuestionType type = session.createQuery("from QuestionType q where q.code = :code", QuestionType.class)
                    .setParameter("code", "SINGLE_CHOICE").getSingleResult();
            Questionnaire questionnaire = Questionnaire.builder().title("Survey").teacher(teacher).build();
            Question question = Question.builder().questionText("Choose a subject").questionType(type).build();
            QuestionOption option = QuestionOption.builder().optionText("Math").optionValue("math").build();
            question.addOption(option);
            questionnaire.addQuestion(question);
            Question another = Question.builder().questionText("Choose another subject").questionType(type)
                    .orderIndex(1).build();
            questionnaire.addQuestion(another);
            session.persist(questionnaire);
            transaction.commit();

            Long teacherId = teacher.getId();
            Long teacherUserId = teacherUser.getId();
            Long classAId = classA.getId();
            Long generalGroupId = generalGroup.getId();
            Long studentId = student.getId();
            Long questionnaireId = questionnaire.getId();
            session.clear();

            assertThat(session.createQuery("select count(d) from Teacher t join t.departments d where t.id = :id", Long.class)
                    .setParameter("id", teacherId).getSingleResult()).isEqualTo(2);
            assertThat(session.createQuery("select count(m) from UserGroupMembership m where m.user.id = :id", Long.class)
                    .setParameter("id", teacherUserId).getSingleResult()).isEqualTo(2);
            assertThat(session.createQuery("select count(m) from UserGroupMembership m where m.group.id = :id", Long.class)
                    .setParameter("id", classAId).getSingleResult()).isEqualTo(2);
            assertThat(session.createQuery("select count(t) from Department d join d.teachers t where d.departmentId = :code", Long.class)
                    .setParameter("code", "MATH").getSingleResult()).isEqualTo(2);
            assertThat(session.find(Student.class, studentId).getClassGroup().getId()).isEqualTo(classAId);
            assertThat(session.find(UserGroup.class, generalGroupId).getGroupType()).isEqualTo(UserGroup.GroupType.GENERAL);
            UserGroupMembership defaultMembership = session.find(UserGroupMembership.class,
                    new UserGroupMembershipId(generalGroupId, assistantUser.getId()));
            assertThat(defaultMembership.getRole()).isEqualTo(UserGroupMembership.MembershipRole.MEMBER);
            Questionnaire loaded = session.find(Questionnaire.class, questionnaireId);
            assertThat(loaded.getCreatedAt()).isNotNull();
            assertThat(loaded.getQuestions()).hasSize(2);
            assertThat(loaded.getQuestions().getFirst().getQuestionType().getCode()).isEqualTo("SINGLE_CHOICE");
            assertThat(loaded.getQuestions().get(1).getQuestionType().getId())
                    .isEqualTo(loaded.getQuestions().getFirst().getQuestionType().getId());
            assertThat(loaded.getQuestions().getFirst().getOptions()).hasSize(1);
            assertThat(loaded.getQuestions().getFirst().getOptions().getFirst().getQuestion().getId())
                    .isEqualTo(loaded.getQuestions().getFirst().getId());

            try (var connection = DriverManager.getConnection(url, "sa", "")) {
                assertThatThrownBy(() -> {
                    try (var statement = connection.prepareStatement(
                            "INSERT INTO teacher_department(teacher_id, department_id) VALUES (?, -1)")) {
                        statement.setLong(1, teacherId);
                        statement.executeUpdate();
                    }
                }).isInstanceOf(SQLException.class);
                assertThatThrownBy(() -> {
                    try (var statement = connection.prepareStatement(
                            "INSERT INTO user_group_memberships(group_id, user_id, membership_role) VALUES (?, ?, 'TEACHER')")) {
                        statement.setLong(1, classAId);
                        statement.setLong(2, teacherUserId);
                        statement.executeUpdate();
                    }
                }).isInstanceOf(SQLException.class);
                assertThatThrownBy(() -> {
                    try (var statement = connection.prepareStatement("UPDATE students SET class_group_id = NULL WHERE id = ?")) {
                        statement.setLong(1, studentId);
                        statement.executeUpdate();
                    }
                }).isInstanceOf(SQLException.class);
            }
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }

    private MetadataSources metadata(ServiceRegistry registry) {
        return new MetadataSources(registry)
                .addAnnotatedClass(User.class).addAnnotatedClass(Teacher.class)
                .addAnnotatedClass(Department.class).addAnnotatedClass(UserGroup.class)
                .addAnnotatedClass(UserGroupMembership.class).addAnnotatedClass(Student.class)
                .addAnnotatedClass(QuestionType.class).addAnnotatedClass(Questionnaire.class)
                .addAnnotatedClass(Question.class).addAnnotatedClass(QuestionOption.class);
    }
}

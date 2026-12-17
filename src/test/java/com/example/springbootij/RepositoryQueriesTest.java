package com.example.springbootij;

import com.example.springbootij.dto.MembershipSummary;
import com.example.springbootij.entity.*;
import com.example.springbootij.repository.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
class RepositoryQueriesTest {
    @Autowired EntityManager entityManager;
    @Autowired DepartmentRepository departments;
    @Autowired OptionGroupRepository optionGroups;
    @Autowired QuestionOptionRepository options;
    @Autowired QuestionRepository questions;
    @Autowired QuestionnaireRepository questionnaires;
    @Autowired QuestionTypeRepository questionTypes;
    @Autowired StudentRepository students;
    @Autowired TeacherRepository teachers;
    @Autowired UserGroupMembershipRepository memberships;
    @Autowired UserGroupRepository groups;
    @Autowired UserRepository users;

    private User teacherUser;
    private User assistantUser;
    private User studentUser;
    private Teacher teacher;
    private Teacher assistant;
    private Department math;
    private Department science;
    private UserGroup classGroup;
    private Student student;
    private QuestionType choice;
    private OptionGroup choices;
    private Questionnaire survey;

    @BeforeEach
    void createFixture() {
        // Hibernate's test-generated schema does not include the reference SQL timestamp defaults.
        entityManager.createNativeQuery("""
                insert into users(username, user_id, user_label, password_hash, role, created_at) values
                ('teacher', 'T001', 'Teacher One', 'x', 'TEACHER', current_timestamp),
                ('assistant', 'T002', 'Assistant Two', 'x', 'TEACHER', current_timestamp),
                ('student', 'S001', 'Student One', 'x', 'STUDENT', current_timestamp),
                ('student2', 'S002', 'Student Two', 'x', 'STUDENT', current_timestamp)
                """).executeUpdate();
        teacherUser = user("teacher");
        assistantUser = user("assistant");
        studentUser = user("student");
        User studentUser2 = user("student2");

        math = Department.builder().departmentId("MATH").departmentLabel("Mathematics").build();
        science = Department.builder().departmentId("SCI").departmentLabel("Science").build();
        entityManager.persist(math);
        entityManager.persist(science);
        teacher = Teacher.builder().user(teacherUser).build();
        teacher.getDepartments().add(math);
        teacher.getDepartments().add(science);
        assistant = Teacher.builder().user(assistantUser).build();
        assistant.getDepartments().add(math);
        entityManager.persist(teacher);
        entityManager.persist(assistant);

        classGroup = UserGroup.builder().name("Class A").groupType(UserGroup.GroupType.CLASS).build();
        entityManager.persist(classGroup);
        student = Student.builder().user(studentUser).classGroup(classGroup).build();
        entityManager.persist(student);
        entityManager.persist(Student.builder().user(studentUser2).classGroup(classGroup).build());
        entityManager.persist(UserGroupMembership.builder().group(classGroup).user(teacherUser)
                .role(UserGroupMembership.MembershipRole.TEACHER).build());
        entityManager.persist(UserGroupMembership.builder().group(classGroup).user(assistantUser)
                .role(UserGroupMembership.MembershipRole.TEACHING_ASSISTANT).build());

        choice = QuestionType.builder().code("SINGLE_CHOICE").label("Single choice").build();
        entityManager.persist(choice);
        choices = OptionGroup.builder().name("Subjects").build();
        choices.addOption(QuestionOption.builder().optionText("Math").optionValue("math").build());
        choices.addOption(QuestionOption.builder().optionText("Science").optionValue("science").build());
        entityManager.persist(choices);
        entityManager.persist(OptionGroup.builder().name("Subjects").build());

        entityManager.createNativeQuery("""
                insert into questionnaires(title, teacher_id, created_at)
                values ('Survey', :teacherId, current_timestamp)
                """).setParameter("teacherId", teacher.getId()).executeUpdate();
        survey = entityManager.createQuery("from Questionnaire q where q.title = 'Survey'", Questionnaire.class)
                .getSingleResult();
        entityManager.persist(Question.builder().questionText("Same question").questionType(choice)
                .questionnaire(survey).optionGroup(choices).orderIndex(0).build());
        entityManager.persist(Question.builder().questionText("Same question").questionType(choice)
                .questionnaire(survey).optionGroup(choices).orderIndex(1).build());
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findsTeachersAndDepartmentsThroughBothSides() {
        assertThat(departments.findByDepartmentId("MATH")).get().extracting(Department::getId).isEqualTo(math.getId());
        assertThat(departments.findByDepartmentId("UNKNOWN")).isEmpty();
        assertThat(departments.findByDepartmentLabel("Mathematics")).hasSize(1);
        assertThat(departments.findByDepartmentLabelContaining("Math")).hasSize(1);
        assertThat(departments.findDistinctByTeachers_Id(teacher.getId()))
                .extracting(Department::getId).containsExactlyInAnyOrder(math.getId(), science.getId());
        assertThat(departments.existsByDepartmentId("MATH")).isTrue();
        assertThat(departments.existsByDepartmentLabel("missing")).isFalse();
        assertThat(departments.existsByDepartmentLabelContaining("Science")).isTrue();
        assertThat(teachers.findByUser_Id(teacherUser.getId())).get().extracting(Teacher::getId)
                .isEqualTo(teacher.getId());
        assertThat(teachers.findByDepartments_Id(math.getId()))
                .extracting(Teacher::getId).containsExactlyInAnyOrder(teacher.getId(), assistant.getId());
        assertThat(teachers.existsByUser_Id(teacherUser.getId())).isTrue();
        assertThat(teachers.existsByDepartments_Id(-1L)).isFalse();
    }

    @Test
    void findsStudentsAndMembershipsWithTheirActualIdsAndRoles() {
        assertThat(users.findByUsername("teacher")).get().extracting(User::getId).isEqualTo(teacherUser.getId());
        assertThat(users.findByUsername("missing")).isEmpty();
        assertThat(users.findByUserId("T001")).get().extracting(User::getUsername).isEqualTo("teacher");
        assertThat(users.findByUserId("missing")).isEmpty();
        assertThat(users.findByUserLabel("Student One")).extracting(User::getId).containsExactly(studentUser.getId());
        assertThat(users.findByRole(User.UserRole.STUDENT)).hasSize(2);
        assertThat(users.existsByUsername("teacher")).isTrue();
        assertThat(users.existsByUserId("T001")).isTrue();
        assertThat(users.existsByUserId("missing")).isFalse();
        assertThat(students.findByUser_Id(studentUser.getId())).get().extracting(Student::getId)
                .isEqualTo(student.getId());
        assertThat(students.findByClassGroup_Id(classGroup.getId())).hasSize(2);
        assertThat(students.findByClassGroup(classGroup)).hasSize(2);
        assertThat(students.findByClassGroup_Id(-1L)).isEmpty();
        assertThat(groups.findByGroupType(UserGroup.GroupType.CLASS)).hasSize(1);
        assertThat(groups.findByMemberships_User_Id(teacherUser.getId())).hasSize(1);
        assertThat(groups.findByStudents_Id(student.getId())).get().extracting(UserGroup::getId)
                .isEqualTo(classGroup.getId());
        assertThat(memberships.findById(new UserGroupMembershipId(classGroup.getId(), teacherUser.getId())))
                .isPresent();
        assertThat(memberships.findByUser_Id(teacherUser.getId())).hasSize(1);
        assertThat(memberships.findByGroup_Id(classGroup.getId())).hasSize(2);
        assertThat(memberships.findByRole(UserGroupMembership.MembershipRole.TEACHER)).hasSize(1);
        assertThat(memberships.findByGroup_IdAndRoleIn(classGroup.getId(), List.of(
                UserGroupMembership.MembershipRole.TEACHER,
                UserGroupMembership.MembershipRole.TEACHING_ASSISTANT))).hasSize(2);
        assertThat(memberships.findSummariesByGroupId(classGroup.getId())).containsExactlyInAnyOrder(
                new MembershipSummary("Class A", "teacher", UserGroupMembership.MembershipRole.TEACHER),
                new MembershipSummary("Class A", "assistant", UserGroupMembership.MembershipRole.TEACHING_ASSISTANT));
    }

    @Test
    void findsQuestionsAndSharedOptionGroupsWithoutAssumingUniqueTextOrNames() {
        assertThat(questionTypes.findByCode("SINGLE_CHOICE")).get().extracting(QuestionType::getId)
                .isEqualTo(choice.getId());
        assertThat(questionTypes.findByCode("missing")).isEmpty();
        assertThat(questionTypes.existsByCode("SINGLE_CHOICE")).isTrue();
        assertThat(optionGroups.findByName("Subjects")).hasSize(2);
        assertThat(options.findByOptionGroup_Id(choices.getId())).hasSize(2);
        assertThat(options.findByOptionGroup_Id(-1L)).isEmpty();
        assertThat(questions.findByQuestionText("Same question")).hasSize(2);
        assertThat(questions.findByQuestionTextContaining("question")).hasSize(2);
        assertThat(questions.findByQuestionType(choice)).hasSize(2);
        assertThat(questions.findByQuestionnaire(survey)).hasSize(2);
        assertThat(questions.findByQuestionnaire_Id(survey.getId())).hasSize(2);
        assertThat(questions.findByOptionGroup_Id(choices.getId())).hasSize(2);
        assertThat(questions.existsByQuestionType(choice)).isTrue();
        assertThat(questions.existsByQuestionnaire(survey)).isTrue();
        assertThat(questionnaires.findByTeacher_Id(teacher.getId())).hasSize(1);
        assertThat(questionnaires.findByTitleContaining("Survey")).hasSize(1);
        assertThat(questionnaires.findByCreatedAt(survey.getCreatedAt())).hasSize(1);
    }

    @Test
    void removingOneDepartmentLinkPreservesTeachersDepartmentsAndOtherLinks() {
        Teacher managedTeacher = teachers.findById(teacher.getId()).orElseThrow();
        managedTeacher.getDepartments().removeIf(department -> department.getId().equals(math.getId()));
        entityManager.flush();
        entityManager.clear();

        assertThat(teachers.findById(teacher.getId())).isPresent();
        assertThat(departments.findById(math.getId())).isPresent();
        assertThat(teachers.findByDepartments_Id(math.getId())).extracting(Teacher::getId)
                .containsExactly(assistant.getId());
        assertThat(teachers.findByDepartments_Id(science.getId())).extracting(Teacher::getId)
                .containsExactly(teacher.getId());
    }

    private User user(String username) {
        return entityManager.createQuery("from User u where u.username = :username", User.class)
                .setParameter("username", username).getSingleResult();
    }
}

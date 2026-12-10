# Relationship proposal: departments, classes and students

These are **standalone learning examples**, not the entities currently used by the application. They are complete Java files intended to be read beside the existing `User.java`. They have not been copied into `src/main/java` and the SQL schema has not been changed. Do not add these classes alongside the existing entities with the same names: they have the same package and class names.

## Intended relationships

- A teacher can join many departments and a department can have many teachers. `Teacher.departments` owns the existing `teacher_department` join table; `Department.teachers` is its inverse.
- A class is a `UserGroup` with `groupType = CLASS`. A teacher's **user** can join several class groups through `UserGroupMembership`. The membership role distinguishes `TEACHER` from `TEACHING_ASSISTANT`. Teacher-type groups continue to use the same `UserGroup` and membership model.
- A `Student` references exactly one class group through `students.class_group_id`. A group can have many students. The sample entity uses a required relationship; if enrollment may happen later, make it optional and allow NULL instead.

For example, Teacher 7 might have `user_id = 101`. Rows `(group_id=11, user_id=101, membership_role=TEACHER)` and `(group_id=12, user_id=101, membership_role=TEACHING_ASSISTANT)` place the same teacher in two classes. The group membership references `users.id`, not `teachers.id`.

The `UserGroupMembership` entity is important: the current `user_group_memberships` table stores a `membership_role` as well as the two IDs. A plain `@ManyToMany` collection with `@JoinTable` does not provide a place to set that role on each link. Its two ID fields are represented by `UserGroupMembershipId`.

## Schema work before adopting this example

The current schema has **no** `students.class_group_id`. For a new database, the intended column would be:

```sql
-- Add only after user_groups and students exist.
ALTER TABLE students
    ADD COLUMN class_group_id BIGINT NOT NULL,
    ADD CONSTRAINT fk_student_class_group
        FOREIGN KEY (class_group_id) REFERENCES user_groups(id);
```

This is a reference for a fresh or already backfilled database, **not an existing-data migration**. Adding a required column to a populated table needs a staged migration: add it nullable, determine each student's class, backfill and validate, then make it NOT NULL and add/validate the foreign key. Preserve teacher and TA memberships. Remove or reconcile existing student CLASS membership rows after their class assignments are migrated.

The foreign key alone does not ensure that the referenced group has `group_type = CLASS`. Also, the current membership table could still hold extra CLASS/STUDENT rows for the same user. Treat `students.class_group_id` as the source of truth for a student's class, and enforce in application logic (or with additional database mechanisms) that those conflicting rows cannot be created. Check that teacher and TA roles reference eligible users as well. The example entities alone do not enforce those cross-table rules.

When implementing, retire the old `ClassGroup` entity: the current schema uses `user_groups`, not `class_groups`. Other existing application code, including the QuestionType exercise and missing TeacherRepository, still needs work. Avoid cascading a delete from a teacher to a shared department or group.

## Assignments in Java

Inside a transaction, assign the owning side of a teacher/department link:

```java
teacher.getDepartments().add(department);
department.getTeachers().add(teacher); // keeps the inverse Java collection in sync
```

Persist an explicit membership for each class and role:

```java
UserGroupMembership membership = UserGroupMembership.builder()
        .user(teacher.getUser())
        .group(classGroup)
        .role(UserGroupMembership.MembershipRole.TEACHER)
        .build();
// Save membership through a repository or EntityManager.
```

The two objects in a membership must already be persisted or otherwise managed appropriately. The example `UserGroupMembershipRepository.java` finds class memberships using the teacher's **user** ID, filtering both group type and role. For example:

```java
var classMemberships = membershipRepository
        .findByUser_IdAndGroup_GroupTypeAndRoleIn(
                teacher.getUser().getId(),
                UserGroup.GroupType.CLASS,
                List.of(UserGroupMembership.MembershipRole.TEACHER,
                        UserGroupMembership.MembershipRole.TEACHING_ASSISTANT));
```

The result contains membership objects; call `getGroup()` on each to access the class while the persistence context is available. Do not confuse `teachers.id` with `users.id`.

## Question types

These examples do not alter question mapping. The existing schema uses database rows in `question_types` and a `questions.question_type_id` foreign key. An enum is an alternative for a fixed code-defined set; if chosen, its value is stored on each question rather than referring to that lookup table. One enum definition can be reused by many different question texts.

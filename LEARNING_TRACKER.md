# SpringBootIJ learning tracker

Last reviewed: 2026-12-14. This file records the project state and the next learning steps so they remain available after a conversation is compacted.

## How to keep this accurate

- A checked **transfer** means the topic has been recorded at the stated destination. It does **not** mean the issue is solved.
- Check an **implementation** item only when the relevant source and an appropriate test support it. A teaching answer, an isolated example, or a successful compile alone does not finish the application work.
- When starting another batch, add the new destination before checking the transfer. Keep the original batch and issue numbers in this file.
- Do not mark a lesson as read without the learner saying so. Review the current working tree before updating this snapshot; repository practice may be uncommitted.

## Current position

- The learner last explicitly reported reading through **Batch 4 lesson 11** on 2026-12-11, and later asked about **Batch 5 lesson 2**. Repository edits and questions do not prove which lessons were read.
- The current stage is **Batch 5: repository practice**. The guide is `visualizer/batch-05-repository-practice-guide.json` and the visualizer is normally available at `http://127.0.0.1:4199/` when its server is running.
- The project intentionally ignores `visualizer/` in Git. Batch lessons are local files; this root tracker is outside that ignore rule, but is not automatically committed or backed up.
- The learner writes the application repository solutions. Full code examples in a batch are for comparison; do not silently replace the learner's in-progress files.

## Batch 4 → Batch 5 transfer log

- [x] Batch 4 #12, current startup and review context → Batch 5 #1.
- [x] Batch 4 #13, `Optional`, `List`, and existence → Batch 5 #2–3.
- [x] Batch 4 #14–15, teacher/user and teacher/department lookups → Batch 5 #5.
- [x] Batch 4 #16–17, composite membership ID and response projection → Batch 5 #6.
- [x] Batch 4 #18, delete behavior → Batch 5 #7.
- [x] Batch 4 #19, question and student/class queries → Batch 5 #3–4.
- [x] Batch 4 #20, actual repository verification and next steps → Batch 5 #8.

## Implementation status at the last review

- [x] `TeacherRepository.findByUser_Id(Long)` has the appropriate path and zero-or-one result shape; verified as an individual query in an isolated H2 probe. This does not establish that the whole repository starts.
- [x] `QuestionRepository.findByQuestionType(QuestionType)` and `findByQuestionnaire(Questionnaire)` use entity-valued parameters matching their fields; exercised in an isolated H2 probe.
- [x] The membership interface has been renamed `UserGroupMembershipRepository`, names `UserGroupMembershipId` as its second generic argument, and `dto/MembershipSummary.java` exists with the projection fields. The interface still incorrectly names itself as the managed entity, so the repository is **not** finished.
- [x] The current entity/reference-schema alignment test passes in H2 MySQL mode, including the reusable option-group mapping. This is not MySQL verification.
- [ ] Correct the renamed membership repository's managed entity type; review its user, group and role paths and test the composite ID and class staff query. See Batch 5 #6.
- [ ] Use `existsBy...` with an appropriate boolean result; correct the current `existBy...` spelling, the `Optional<Question>` existence methods, and the `existsById(Question)` parameter. One department method and the latter question method now return boolean, but still need those corrections. See Batch 5 #2.
- Batch 5 #2 follow-up: the learner asked how to check many students and return a boolean per ID. `Student.classGroup` supports a class-based example; a student–department relationship is not currently mapped and would need a design decision before a department query can be implemented.
- [ ] Use the actual primary-key type and result cardinality: `Student.classGroup.id` and `Department.id` are `Long`; a class may contain many students. See Batch 5 #3–5.
- [ ] Review `QuestionRepository` ID overloads, non-unique question text, numeric `Containing`, and nonexistent `optionType`; retain the valid entity-valued lookups. See Batch 5 #3.
- [ ] Review the remaining `DepartmentRepository`, `UserRepository`, `UserGroupRepository`, `QuestionnaireRepository`, and `QuestionOptionRepository` paths, ID overloads and result types. Some methods in these files were not changed in the latest attempt. See Batch 5 #2, #3, #7 and #8.
- [ ] Decide which delete use cases are needed and distinguish deleting a teacher or student from removing a relationship. Test the intended deletion scope and transaction. See Batch 5 #7.
- [ ] Create and test the `QuestionTypeRepository` exercise when ready; `QuestionType` and its accessors exist, but the repository is not currently present. Batch 2 #3_3; Batch 4 #9; Batch 5 #8.
- [ ] Run `./mvnw verify` after correcting the repositories and add meaningful repository tests for no matches, multiple matches, membership IDs and deletion. The clean build on 2026-12-14 failed at `repository.UserGroupMembership` being an unmanaged type; another error may appear first on a later run.

## Earlier issues that must remain visible

The completed entity design and historical findings are in Batch 1 and Batch 2. A status below describes the **remaining** work, not whether the original report was useful.

- [x] Batch 1 #8 and Batch 2 #12 transferred to the repository/startup work in Batch 5 #1 and #8. **Still open:** a working full application context, real database initialization and migration.
- [x] Batch 2 #3_3 transferred to Batch 5 #8. **Partly open:** `QuestionType` mapping and editable fields exist; lookup repository and its test remain an exercise.
- [x] Batch 2 #10_1 transferred to the option-group and service-policy backlog below. **Partly open:** reusable groups are mapped and H2-tested; type rules, stable ordering or versioning, and migration decisions remain.
- [x] Batch 2 #13 transferred to the database/migration stage below. **Open:** MySQL setup, migration for existing data and validation against MySQL.
- [x] Batch 2 #14 transferred to the service-policy stage below. **Open:** rules connecting global user roles, profiles and group membership roles, plus safe response handling.
- [x] Batch 2 #15 transferred to Batch 5 #6 and the service-policy stage. **Partly open:** group/membership mappings exist; class staff queries and eligibility rules remain.
- Batch 1 #1, #2, #5 and #7 and Batch 2 #1, #2, #3, #3_1, #3_2, #4, #5, #6, #8, #9 and #11 are recorded as resolved in their historical batches. Batch 1 #3, #4, #6 and Batch 2 #7 and #10 were superseded by the newer design. Batch 1 #9 is learning/reference material.

## Later stages, after repositories work

1. **Services:** constructor injection, transaction boundaries, missing-row handling, allowed group/role combinations, option-group rules and safe DTO mapping. `QuestionnaireService` is currently only a placeholder.
2. **Controllers:** request/response DTOs, validation, HTTP status codes and controller tests. No questionnaire controller has been implemented.
3. **Database and migration:** deliberately configure a MySQL datasource, choose initialization/migration ownership, and validate on disposable MySQL. The SQL under `src/main/resources/static/schema.sql` describes a fresh database; it is not an existing-data migration.
4. **Shared option groups:** decide whether published questions need option snapshots or versions, whether option order is required, and how existing question-owned options would migrate. No live database migration has been run.

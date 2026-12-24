# SpringBootIJ learning tracker

Last reviewed: 2026-12-24. This file records the project state and the next learning steps so they remain available after a conversation is compacted.

## How to keep this accurate

- A checked **transfer** means the topic has been recorded at the stated destination. It does **not** mean the issue is solved.
- Check an **implementation** item only when the relevant source and an appropriate test support it. A teaching answer, an isolated example, or a successful compile alone does not finish the application work.
- When starting another batch, add the new destination before checking the transfer. Keep the original batch and issue numbers in this file.
- Do not mark a lesson as read without the learner saying so. Review the current working tree before updating this snapshot; repository practice may be uncommitted.

## Current position

- **2026-12-24 current status (verified):** the working tree is clean at `4b019e3 Update OptionGroupService.java` (2026-12-22). `.\mvnw.cmd -B -ntp clean test` (JDK 25) passed: **BUILD SUCCESS, 7 tests, 0 failures**. Those 7 are the same tests as on 2026-12-22; no new test has been added since `ac1ab95`. **Done since the last checkpoint:** `DepartmentService.existsById` rename and comment cleanup; `OptionGroupService` written (2026-12-22, commits `9a3b803` and `4b019e3`): `getOptionGroupsByName`, `getOptions`, `@Transactional createOptionGroup`, `addOption`, `removeOption`; it compiles. **Open:** no `OptionGroupServiceTest`; `createOptionGroup` does not validate each incoming option (null/blank text or value, or an option with an existing id); `createDepart` still does not validate a blank `departmentLabel`; `DepartmentServiceTest` only covers create success (rename, duplicate code, unknown id, blank label untested); no `TeacherServiceTest` or `StudentServiceTest`; `UserGroupService` not started; `schema.sql` still has `CHARSET=utfmb4` and no `questionnaire_authors.author_user_id` FK. **Next:** write `OptionGroupServiceTest`, then the tests for the earlier services, then `UserGroupService`.
- The learner last explicitly reported reading through **Batch 4 lesson 11** on 2026-12-11, and later asked about **Batch 5 lessons 2 and 7**. Repository edits and questions do not prove which lessons were read.
- Batch 5 repository corrections and H2 verification are complete. **Batch 6: service lessons** has a short roadmap, a teaching example and suggested practice; the guide is `../coding-issue-visualizer/batch-06-service-learning-plan.json`. **Batch 7: service coverage** records the current compile status, the recommended 9-service map, which services to merge and the next exercises; the guide is `../coding-issue-visualizer/batch-07-service-coverage-and-next-services.json`.
- The learner moved the lesson files to the separate `../coding-issue-visualizer/` Git repository. Those files require their own commit for backup. The old `SpringBootIJ/visualizer/` directory is intentionally Git-ignored; previously staged files there were preserved.
- The refreshed Batch 4 file was unavailable after the visualizer files disappeared. Lessons 1–11 were restored from the saved archive; lessons 12–20 were reconstructed from the tracker and Batch 5, and are labelled as reconstructions.
- The learner asked to finish the repository work and preserve a Batch 5 backup. Continue teaching services through small exercises; do not silently implement service exercises for the learner.
- **Historical snapshot (2026-12-17/18; superseded by the verified 2026-12-22 status above):** the learner added `QuestionTypeService`, `QuestionService` and `UserService`, and changed `User`/`Questionnaire` and the reference schema. On 2026-12-17 a direct javac compile of `src/main/java` reported **10 errors, all in `QuestionnaireService`** (static repository calls, invalid `!` checks, nonexistent `QuestionnaireRepository.create`, `Optional`/`List` mismatches and a missing return). `QuestionService`, `QuestionTypeService` and `UserService` compile. On 2026-12-18 two small fixes were applied: `QuestionService` renamed `getQueestionByText` to `getQuestionByText`, and `UserService` gained `@Service`; its six methods are still package-private. The questionnaire authorship change (commit 99aee94) removed `Questionnaire.teacher`, while `QuestionnaireRepository.findByTeacher_Id`, the reference schema's `teacher_id`/`questionnaire_authors` DDL and the tests still assume that relationship; this will block context startup even after the compile errors are fixed. Batch 7 records the fixes and the recommended service set; only those two small fixes have been applied to the learner's source. A 2026-12-18 `./mvnw.cmd -DskipTests compile` check again found 10 errors in `QuestionnaireService`. A scratch-copy probe confirmed that the context fails with `No property 'teacher' found for type 'Questionnaire'` from `QuestionnaireRepository.findByTeacher_Id`.
- The learner previously started `QuestionnaireService`; Batch 6 #5 provided a tested read-method comparison without modifying the learner's file. The follow-up about several matches versus a missing record is recorded in Batch 6 #5_1 with two teaching excerpts; it has not been applied to the learner's source.

## Batch 4 → Batch 5 transfer log

- [x] Batch 4 #12, current startup and review context → Batch 5 #1.
- [x] Batch 4 #13, `Optional`, `List`, and existence → Batch 5 #2–3.
- [x] Batch 4 #14–15, teacher/user and teacher/department lookups → Batch 5 #5.
- [x] Batch 4 #16–17, composite membership ID and response projection → Batch 5 #6.
- [x] Batch 4 #18, delete behavior → Batch 5 #7.
- [x] Batch 4 #19, question and student/class queries → Batch 5 #3–4.
- [x] Batch 4 #20, actual repository verification and next steps → Batch 5 #8.

## Batch 5 → Batch 6 transfer log

- [x] Batch 5 #7, safe teacher–department unlinking and transaction boundaries → Batch 6 #1, step 4 and #4, step 4. **Still open:** implementing and testing the service use case.
- [x] Batch 2 #10_1, shared option-group policy → Batch 6 #1, step 5. **Still open:** type rules, editing/versioning decisions and migration.
- [x] Batch 2 #14–15, user roles and group membership rules → Batch 6 #1, step 5. **Still open:** agreeing and implementing service policy.

## Repository implementation status

- [x] Corrected query paths, ID and enum types, existence method spelling and result cardinalities across the repositories. Removed misleading bulk-delete experiments; inherited `deleteById(Long)` deletes an entity and must not be confused with unlinking. Batch 5 #2–5 and #7.
- [x] Added `QuestionTypeRepository` for unique-code lookup and `OptionGroupRepository`/option-group queries for reusable sets. Batch 2 #3_3; Batch 4 #9; Batch 5 #3 and #8.
- [x] Tested the current membership repository, composite ID, teacher/assistant role queries and summary projection against H2 as part of the project's repository test. Batch 5 #6.
- [x] `./mvnw clean verify` passed for the Batch 5 snapshot on 2026-12-15: full Spring context, H2 repository queries, a teacher–department unlink check and the separate reference-schema alignment test. This is not a MySQL verification. **2026-12-22:** after the Lesson 5 work, `.\mvnw.cmd -B -ntp clean verify` passes with 7 tests, including the new `DepartmentServiceTest`.
- [x] Questionnaire ownership resolved as **one teacher owner plus authors contributors**: `Questionnaire.teacher` is mapped again and `findByTeacher_Id` works; the context starts and both test classes pass. **Still open from Batch 7 #4:** `schema.sql` still has `CHARSET=utfmb4` on `questionnaire_authors` and no `author_user_id` foreign key.
- [ ] The teacher–department unlink is implemented in `TeacherService.removeDepartmentFromTeacher` (2026-12-21) but has no H2 service test yet; entity-delete policies remain undecided. Batch 6 #1, step 4.
- Batch 5 #2 follow-up: the learner asked how to check many students and return a boolean per ID. `Student.classGroup` supports a class-based example; a student–department relationship is not currently mapped and would need a design decision before a department query can be implemented.

## Earlier issues that must remain visible

The completed entity design and historical findings are in Batch 1 and Batch 2. A status below describes the **remaining** work, not whether the original report was useful.

- [x] Batch 1 #8 and Batch 2 #12 transferred to the repository/startup work in Batch 5 #1 and #8. **Verified:** full application context starts with test H2. **Still open:** real database configuration, initialization and migration.
- [x] Batch 2 #3_3 transferred to Batch 5 #8. **Verified in H2:** `QuestionType` mapping, lookup repository and code lookup test. **Still open:** initialization and use against the intended real database.
- [x] Batch 2 #10_1 transferred to the option-group and service-policy backlog below. **Partly open:** reusable groups are mapped and H2-tested; type rules, stable ordering or versioning, and migration decisions remain.
- [x] Batch 2 #13 transferred to the database/migration stage below. **Open:** MySQL setup, migration for existing data and validation against MySQL.
- [x] Batch 2 #14 transferred to the service-policy stage below. **Open:** rules connecting global user roles, profiles and group membership roles, plus safe response handling.
- [x] Batch 2 #15 transferred to Batch 5 #6 and the service-policy stage. **Partly open:** group/membership mappings exist; class staff queries and eligibility rules remain.
- Batch 1 #1, #2, #5 and #7 and Batch 2 #1, #2, #3, #3_1, #3_2, #4, #5, #6, #8, #9 and #11 are recorded as resolved in their historical batches. Batch 1 #3, #4, #6 and Batch 2 #7 and #10 were superseded by the newer design. Batch 1 #9 is learning/reference material.

## Batch 6 service plan and practice

One small lesson at a time; the learner can write exercises and see answers in a later batch.

1. **#1 Roadmap:** place the service between controller and repository; then learn injection, missing records, transactions and service rules.
2. **#2 Worked example:** an annotated `QuestionTypeService.getLabelByCode` was tested in an isolated H2 copy; this teaching file is not an application implementation.
3. **#3 First exercise:** `@Service` is now present in the source. Fix the attempted list methods and try `getTitleById(Long)`, including a choice for missing records. Later exercises suggest creating and renaming; `QuestionnaireSummary` is a proposed DTO and does not yet exist.
4. **#4 Batch 5 links:** connect the existing question, student, teacher and membership repository methods to possible service use cases; revisit the teacher–department unlink example.
5. **#5 Current service review:** compare `List` with `Optional`, the user's attempted read methods and an isolated H2-tested read-only example. Creation and renaming remain guided exercises.
6. **#5_1 Lists, missing records and optional parent checks:** a follow-up to #5; keep `List` for collection queries, use `Optional` for one required questionnaire, and check `TeacherRepository` separately if a missing teacher must be reported.

- [ ] Correct and test the current questionnaire list methods and the first questionnaire service exercise. The tested comparison file is teaching material; it has not been applied to the learner's source.
- [x] Batch 6 #5_1 records the guidance and two labeled service excerpts for the list-versus-required-record follow-up. **Still open:** the learner applies the guidance to `QuestionnaireService` and tests the behavior.
- [ ] Decide which additional questionnaire methods the application needs, then learn DTOs, write transactions and tests before implementing them.
- [ ] Decide and test group/role rules and shared-option policy; these remain design choices.

After services: controllers, request/response DTOs, validation and HTTP tests. Configure and validate MySQL deliberately; the reference SQL describes a fresh database, not an existing-data migration. Decide shared-option snapshots, ordering and migration separately.

## Batch 7 service coverage plan

- [x] Recorded in Batch 7: the current compile/wiring status, a repository-to-service map (11 repositories, 9 services), the merge decisions (options inside `OptionGroupService`, membership inside `UserGroupService`) and the next service exercises.
- [x] Reviewed every Batch 6 record on 2026-12-17 and updated its `review_status`/`status_note` in place: #1 In progress; #2 Applied (the `QuestionTypeService` example is now in the source and compiles); #3, #4, #5 and #5_1 Partly open. Batch 6 is not all solved. The new service-coverage review stays in Batch 7 because it has a new timestamp/source and broader findings; Batch 6 remains the historical lesson/practice batch. Batch 7 #9 records the full status list.
- [x] 2026-12-18: Verified Batch 7 against the working tree and rewrote it for an i-have-adhd reader. It starts with the next action and groups the records as Start here, Do now, Reference, Later, and History.
- [x] `QuestionnaireService` compiles (teacher mapping restored; create, metadata update, replace and upsert implemented) and `UserService` methods are public with `User.UserRole` accepted. Verified by the 2026-12-22 full build.
- [ ] Service tests for the Lesson 5 writes: finish `DepartmentServiceTest` (rename, duplicate code, unknown id, blank label), then add `TeacherServiceTest` (department removal persisted, missing teacher) and `StudentServiceTest` (move to a CLASS group, reject a non-CLASS group, missing student).
- [ ] Add and test the remaining two services. **Written, compiling, untested:** `OptionGroupService` (with `QuestionOptionRepository`) — needs `OptionGroupServiceTest`. **Not started:** `UserGroupService` (with `UserGroupMembershipRepository`). `TeacherService`, `StudentService` and `DepartmentService` exist and compile; only `DepartmentService.createDepart` has a passing test.

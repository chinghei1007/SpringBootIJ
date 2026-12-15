# SpringBootIJ learning tracker

Last reviewed: 2026-12-15. This file records the project state and the next learning steps so they remain available after a conversation is compacted.

## How to keep this accurate

- A checked **transfer** means the topic has been recorded at the stated destination. It does **not** mean the issue is solved.
- Check an **implementation** item only when the relevant source and an appropriate test support it. A teaching answer, an isolated example, or a successful compile alone does not finish the application work.
- When starting another batch, add the new destination before checking the transfer. Keep the original batch and issue numbers in this file.
- Do not mark a lesson as read without the learner saying so. Review the current working tree before updating this snapshot; repository practice may be uncommitted.

## Current position

- The learner last explicitly reported reading through **Batch 4 lesson 11** on 2026-12-11, and later asked about **Batch 5 lessons 2 and 7**. Repository edits and questions do not prove which lessons were read.
- Batch 5 repository corrections and H2 verification are complete. **Batch 6: service lessons** is at the planning stage; the local guide is `visualizer/batch-06-service-learning-plan.json`.
- The project intentionally ignores `visualizer/` in Git. Batch lessons are local files; this root tracker is outside that ignore rule, but is not automatically committed or backed up.
- The learner asked to finish the repository work and preserve a Batch 5 backup. Continue teaching services through small exercises; do not silently implement service exercises for the learner.

## Batch 4 → Batch 5 transfer log

- [x] Batch 4 #12, current startup and review context → Batch 5 #1.
- [x] Batch 4 #13, `Optional`, `List`, and existence → Batch 5 #2–3.
- [x] Batch 4 #14–15, teacher/user and teacher/department lookups → Batch 5 #5.
- [x] Batch 4 #16–17, composite membership ID and response projection → Batch 5 #6.
- [x] Batch 4 #18, delete behavior → Batch 5 #7.
- [x] Batch 4 #19, question and student/class queries → Batch 5 #3–4.
- [x] Batch 4 #20, actual repository verification and next steps → Batch 5 #8.

## Batch 5 → Batch 6 transfer log

- [x] Batch 5 #7, safe teacher–department unlinking and transaction boundaries → Batch 6 #1, step 4. **Still open:** implementing and testing the service use case.
- [x] Batch 2 #10_1, shared option-group policy → Batch 6 #1, step 5. **Still open:** type rules, editing/versioning decisions and migration.
- [x] Batch 2 #14–15, user roles and group membership rules → Batch 6 #1, step 5. **Still open:** agreeing and implementing service policy.

## Repository implementation status

- [x] Corrected query paths, ID and enum types, existence method spelling and result cardinalities across the repositories. Removed misleading bulk-delete experiments; inherited `deleteById(Long)` deletes an entity and must not be confused with unlinking. Batch 5 #2–5 and #7.
- [x] Added `QuestionTypeRepository` for unique-code lookup and `OptionGroupRepository`/option-group queries for reusable sets. Batch 2 #3_3; Batch 4 #9; Batch 5 #3 and #8.
- [x] Tested the current membership repository, composite ID, teacher/assistant role queries and summary projection against H2 as part of the project's repository test. Batch 5 #6.
- [x] `./mvnw clean verify` passed on 2026-12-15: full Spring context, H2 repository queries, a teacher–department unlink check and the separate reference-schema alignment test. This is not a MySQL verification.
- [ ] Implement and test the actual teacher–department unlink service and decide entity-delete policies. The Batch 5 example and repository-level relationship test do not implement this use case. Batch 6 #1, step 4.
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

## Batch 6 service plan

One small lesson at a time; the learner can write exercises and see answers in a later batch.

1. Place the service between the controller and repository using the existing `QuestionnaireService` placeholder.
2. Learn `@Service`, constructor injection and Spring-managed objects; first exercise: register the placeholder as a bean.
3. Fetch one questionnaire by ID, understand `Optional`, and choose how the service reports a missing record.
4. Learn transactions, managed entities and safe teacher–department unlinking before implementing a write use case.
5. Test service behavior and learn clear response objects, then decide group/role and shared-option policy with the learner.

After services: controllers, request/response DTOs, validation and HTTP tests. Configure and validate MySQL deliberately; the reference SQL describes a fresh database, not an existing-data migration. Decide shared-option snapshots, ordering and migration separately.

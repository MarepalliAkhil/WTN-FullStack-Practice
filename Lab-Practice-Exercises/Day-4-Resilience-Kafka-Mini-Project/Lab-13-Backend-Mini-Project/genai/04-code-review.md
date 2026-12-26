# GenAI Exercise 4 - AI review of a Spring Boot service class

**Tool:** Claude (Anthropic)

**Prompt:** "Review this Spring Boot service class (`marks-service/.../service/MarksService.java`) and list possible improvements, with reasons and priority."

## What is already good

- Constructor injection with `final` fields: easy to test, which the Mockito tests use.
- Calls to other services go through Feign interfaces, with no hard-coded URLs.
- Feign errors are translated: missing student or course → 400, service down → 503, instead of a raw 500.
- The validation rules are on the entity and enforced with `@Valid` in the controller.

## Improvements found

| # | Finding | Why it matters | Priority | Status |
|---|---|---|---|---|
| 1 | `reportCard` calls Course Service **once per marks row** (N+1 remote calls) | A student with 8 courses makes 8 HTTP calls; slow and fragile | High | Suggested: add `GET /courses?ids=1,2,3` to Course Service and call it once |
| 2 | No circuit breaker on the Feign calls in Marks Service | If Course Service hangs, each request waits for the 3 s timeout | Medium | Suggested: reuse the Resilience4J setup from Student Service (Lab 11) |
| 3 | Deleting a student does not tell Marks Service | The student's marks and marks sheet stay behind (seen in exercise 3: a sheet remained for a deleted student) | Medium | Suggested: publish a `StudentDeletedEvent` to Kafka and delete in the consumer |
| 4 | The same student can get two marks rows for the same course | Averages could be wrong | Medium | Suggested: unique constraint on (student_id, course_id) plus a 409 check |
| 5 | Read methods have no `@Transactional(readOnly = true)` | Small performance and clarity gain | Low | Suggested |
| 6 | Entities (`Marks`) are returned directly from the controller | The API is tied to the table structure | Low | Suggested: use response DTOs (as `ReportCard` already does) |
| 7 | Score average rounding is done with `Math.round(x * 100) / 100.0` | Fine for display; BigDecimal would be exact | Low | Kept as is: display only |

## How the review was checked

- **#1** confirmed by reading the code: `reportCard` calls `fetchCourse` inside a `map(...)` over the marks rows.
- **#3** confirmed with real data: after the Postman clean-up deleted the new student, `marks_sheets` still contained the row (exercise 3, Q7).
- **#4** confirmed: the `marks` table has no unique key on (student_id, course_id).

The suggestions were not all applied, so that this lab stays focused on the required features. They are listed as next steps.

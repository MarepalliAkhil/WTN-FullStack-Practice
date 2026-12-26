# application-service

**Applications** with the eligibility checklist, the **one-click selection pipeline** through the drive's rounds,
offers, the history of every move, **placement records**, **reports**, drive statistics, the CSV export and the
students' **placement assistant**.

| | |
|---|---|
| Port | 8083 |
| Database | `placement_application_db` (tables `applications`, `application_answers`, `application_history`, `placement_records`) |
| Swagger UI | http://localhost:8083/swagger-ui.html |
| Kafka produces | `application-status-changed` (the student gets a notification and an e-mail) |
| Kafka consumes | `student-registered`, `student-updated`, `student-deleted` (keeps `placement_records` in step) |
| Calls | student-service `GET /students/{id}`, `GET /students/me/resumes` and `GET /students/me/resumes/{id}`; company-service `GET /drives/{id}` and `GET /drives?status=OPEN`, through OpenFeign; circuit breaker `driveDetails` for the job feed and "my applications" |

## How applying works

1. **Duplicate check:** a second application to the same drive gets **409** (also when two arrive at the same moment: unique key).
2. **Fetch data:** the student and the drive are read from the other services. If one of them is down, the answer is **503** and nothing is saved.
3. **Eligibility checklist:** `EligibilityChecker` checks verification, open drive, last date, branch, batch, CGPA, backlogs, 10th %, 12th % and the placement policy (a placed student only for drives that allow it and pay more). It answers **400** with every reason that fails. The same checklist is shown to the student (`/applications/me/eligibility/{driveId}`, `/applications/me/feed`).
4. **Resume and answers:** the resume must be one of the student's own (checked in student-service); required questions must be answered, Yes/No and choice answers must be valid.
5. **Save and notify:** the application is saved with a **snapshot** of the profile, the resume title and the answers; the history gets "Applied"; `application-status-changed` is sent.

## The pipeline (FACULTY / recruiter or ADMIN)

- **One click** (`PUT /applications/{id}/advance`): Applied → Round 1 → Round 2 → … → the last round → **SELECTED** (offer PENDING). The rounds are read from the drive.
- **Reject** at any step (`PUT /applications/{id}/reject`); the round where it happened is kept.
- **Bulk** (`POST /applications/bulk`): ADVANCE or REJECT many; every one that can move is moved, the others are listed with the reason.
- **History** (`application_history`): from, to, remarks, who, when, for every move.
- **Student:** withdraws before being shortlisted; **accepts or declines** the offer. Accepting a full-time or internship + PPO offer marks the student **placed** (a better offer replaces an earlier one).

**Reports:** `GET /reports/summary` (totals, placement %, highest and average package, by branch, by status, by
company), `GET /reports/drives/{driveId}` (applications, reached / current / cleared per round, offers), and
`GET /applications/export?driveId=` (CSV for Excel, one column per question; formulas neutralised).

## The placement assistant (`/assistant/chat`, STUDENT)

`AssistantService` answers from the application's own data: the student's profile, the open drives with the
eligibility checklist (`FeedService`), the student's applications and rounds, the placement statistics
(`ReportService`) and the skills of the drives. It recognises the question (jobs, eligibility, one company,
applications, offers, deadlines, packages, statistics, interview preparation, skills), and answers with lists and
follow-up suggestions. `SkillCatalog` knows 36 skills: other names, what they are used for, a 4-step plan and free
resources; it reads the drives' "skills wanted" and finds the student's missing skills.

Optional: with `GEMINI_API_KEY` (a free key from https://aistudio.google.com) in `wipro-local.properties`,
questions outside the data (for example "explain polymorphism") go to Google Gemini (`GeminiClient`) with a summary
of this student's own data and the overall statistics, never other students' details. The key is sent in the
`x-goog-api-key` header. `AI_MODEL` chooses the model (default `gemini-flash-latest`). Without a key, or when
Gemini does not answer, the built-in answers are used.

## Run and test

Settings: `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET`, from `wipro-local.properties` or environment variables;
optional `GEMINI_API_KEY`, `AI_MODEL`.

```
cd Capstone-Project\application-service
mvnw.cmd spring-boot:run
mvnw.cmd test
```

`mvnw.cmd test` runs 56 tests.

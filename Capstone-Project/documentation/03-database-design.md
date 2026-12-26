# 3. Database Design

![ER diagram](er-diagram.png)

Diagram source: `er-diagram.dot` (Graphviz). The exact tables are in [`../database/02-schema.sql`](../database/02-schema.sql).

**Database per service:** each microservice owns its own MySQL database. No service reads another service's tables.

- **Data needed from another service** is fetched through its REST API (Feign) or received through a Kafka event.
- **IDs from another service** (`student_id`, `drive_id`, `resume_id` in `applications`) are stored as plain numbers, not foreign keys.

## placement_student_db (student-service)

| Table | Columns | Notes |
|---|---|---|
| `users` | `user_id` PK, `email` UNIQUE, `password_hash`, `role` (ADMIN / FACULTY / STUDENT), `student_id` UNIQUE NULL, `created_at` | Login accounts. Only BCrypt hashes are stored. `student_id` is set only for STUDENT accounts. FACULTY = faculty / recruiter |
| `students` | `student_id` PK, `roll_number` UNIQUE, `full_name`, `email` UNIQUE, `phone`, `branch`, `graduation_year`, `cgpa` (0-10), `backlogs` (active), `tenth_percent`, `twelfth_percent`, `skills`, `linkedin_url`, `github_url`, `resume_link` (portfolio), `verification_status` (PENDING / VERIFIED / REJECTED), `verification_remarks`, `created_at`, `updated_at` | Student placement profile |
| `resumes` | `resume_id` PK, `student_id`, `title`, `file_name`, `size_bytes`, `data` (the PDF, MEDIUMBLOB), `default_resume`, `uploaded_at` | At most 5 per student, PDF only, at most 2 MB. The list is read without the `data` column. Index on `student_id` |
| `notifications` | `notification_id` PK, `student_id`, `type` (DRIVE_PUBLISHED / APPLICATION_STATUS / PROFILE_VERIFICATION / ANNOUNCEMENT), `message`, `read_flag`, `created_at` | Index on `student_id`. `type` is a VARCHAR, so new types need no database change |
| `mail_campaigns` | `campaign_id` PK, `subject`, `message`, `audience` (in words), `recipients`, `also_notified`, `sent_by`, `created_at` | The e-mails written by the ADMIN |
| `mail_log` | `mail_id` PK, `to_address`, `subject`, `campaign_id` NULL, `status` (SENT / FAILED / NOT_SENT / SKIPPED), `error`, `created_at` | Every e-mail and its result (the text is not stored again). Indexes on `campaign_id` and `to_address` |

## placement_company_db (company-service)

| Table | Columns | Notes |
|---|---|---|
| `companies` | `company_id` PK, `name` UNIQUE, `industry`, `website`, `location`, `description`, `created_at` | |
| `drives` | `drive_id` PK, `company_id` FK → companies; job: `job_role`, `job_type` (FULL_TIME / INTERNSHIP / INTERNSHIP_PPO), `job_location`, `work_mode` (ON_SITE / HYBRID / REMOTE), `openings`, `joining_date`, `description`; package: `package_lpa` (CTC), `base_salary_lpa`, `stipend_per_month`, `joining_bonus`, `bond_months`; eligibility: `min_cgpa`, `max_backlogs`, `graduation_year`, `min_tenth_percent`, `min_twelfth_percent`, `required_skills`, `allow_placed_students`; `resume_required`, `last_date_to_apply`, `drive_date`, `status` (DRAFT / OPEN / CLOSED / COMPLETED), `created_at` | A placement drive (job posting) |
| `drive_branches` | `drive_id` FK, `branch` | Allowed branches, one row each |
| `drive_benefits` | `drive_id` FK, `benefit` | Benefits, one row each |
| `drive_rounds` | `round_id` PK, `drive_id` FK, `round_no`, `name`, `mode` (ONLINE / OFFLINE), `round_date`, `venue` | The selection process in order (the drive flow) |
| `drive_questions` | `question_id` PK, `drive_id` FK, `question_no`, `text`, `type` (TEXT / YES_NO / CHOICE), `options` (separated by `|`), `required` | The application form |

## placement_application_db (application-service)

| Table | Columns | Notes |
|---|---|---|
| `applications` | `application_id` PK, `student_id`, `drive_id`; snapshot: `student_name`, `roll_number`, `email`, `phone`, `branch`, `graduation_year`, `cgpa`, `backlogs`, `tenth_percent`, `twelfth_percent`, `skills`, `resume_id`, `resume_title`; copy of the drive: `company_name`, `job_role`, `job_type`, `package_lpa`; progress: `status` (APPLIED / IN_PROCESS / SELECTED / REJECTED / WITHDRAWN), `current_round`, `current_round_name`, `offer_status` (PENDING / ACCEPTED / DECLINED), `offer_responded_at`, `remarks`, `applied_at`, `updated_at` | UNIQUE (`student_id`, `drive_id`). `current_round` 0 = not shortlisted yet |
| `application_answers` | `answer_id` PK, `application_id` FK, `question_id`, `question_no`, `question_text` (copy), `answer` | The student's answers |
| `application_history` | `history_id` PK, `application_id`, `from_stage`, `to_stage`, `remarks`, `changed_by` (e-mail), `changed_at` | Every move: who, when, from which stage to which. Index on `application_id` |
| `placement_records` | `record_id` PK, `student_id` UNIQUE, `student_name`, `roll_number`, `branch`, `graduation_year`, `placed`, `company_name`, `package_lpa`, `registered_at`, `placed_at` | Created from the Kafka event `student-registered`. Set to placed when the student **accepts** a full-time or internship + PPO offer (a better offer replaces an earlier one). Used for reports and the placement policy |

**Why `applications` keeps copies of data (snapshot):** the student's academic details, the resume used and the
company details are copied in when the student applies. The company sees exactly what was sent, later profile
changes do not change it, and lists, CSV exports and reports are built without calling other services.

## Main relationships

| Relationship | Kind |
|---|---|
| `users` – `students` | 0..1 : 1 (each student has one login; staff have none) |
| `students` – `resumes` | 1 : 0..5 |
| `students` – `notifications` | 1 : N |
| `companies` – `drives` | 1 : N |
| `drives` – `drive_branches`, `drive_benefits`, `drive_questions` | 1 : N |
| `drives` – `drive_rounds` | 1 : N, ordered by `round_no` |
| `applications` – `application_answers` | 1 : N |
| `applications` – `application_history` | 1 : N |
| student – `applications` | 1 : N, by ID, across services |
| drive – `applications` | 1 : N, by ID, across services |
| student – `placement_records` | 1 : 1, kept in step by Kafka events |

SQL scripts are in [`../database`](../database): `00-reset-databases.sql` (start again with empty databases),
`01-create-databases.sql`, `02-schema.sql`, `03-sample-data.sql`, `04-report-queries.sql`.

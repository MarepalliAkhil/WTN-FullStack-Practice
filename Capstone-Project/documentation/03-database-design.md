# 3. Database Design

![ER diagram](er-diagram.png)

Diagram source: `er-diagram.dot` (Graphviz).

**Database per service:** each microservice owns its own MySQL database. No service reads another service's tables.

- **Data needed from another service** is fetched through its REST API (Feign) or received through a Kafka event.
- **IDs from another service** (`student_id`, `drive_id` in `applications`) are stored as plain numbers, not foreign keys.

## placement_student_db (student-service)

| Table | Columns | Notes |
|---|---|---|
| `users` | `user_id` PK, `email` UNIQUE, `password_hash`, `role` (ADMIN / FACULTY / STUDENT), `student_id` UNIQUE NULL, `created_at` | Login accounts. Only BCrypt hashes are stored. `student_id` is set only for STUDENT accounts |
| `students` | `student_id` PK, `roll_number` UNIQUE, `full_name`, `email` UNIQUE, `phone`, `branch`, `graduation_year`, `cgpa` (0-10), `backlogs`, `skills`, `resume_link`, `verification_status` (PENDING / VERIFIED / REJECTED), `verification_remarks`, `created_at`, `updated_at` | Student placement profile |
| `notifications` | `notification_id` PK, `student_id`, `type` (DRIVE_PUBLISHED / APPLICATION_STATUS / PROFILE_VERIFICATION), `message`, `read_flag`, `created_at` | Index on `student_id` |

## placement_company_db (company-service)

| Table | Columns | Notes |
|---|---|---|
| `companies` | `company_id` PK, `name` UNIQUE, `industry`, `website`, `location`, `description`, `created_at` | |
| `drives` | `drive_id` PK, `company_id` FK → companies, `job_role`, `job_type` (FULL_TIME / INTERNSHIP), `package_lpa`, `job_location`, `min_cgpa`, `max_backlogs`, `graduation_year`, `last_date_to_apply`, `drive_date`, `status` (DRAFT / OPEN / CLOSED / COMPLETED), `description`, `created_at` | A placement drive with its eligibility rules |
| `drive_branches` | `drive_id` FK → drives, `branch` | Branches allowed in a drive (one row per branch) |

## placement_application_db (application-service)

| Table | Columns | Notes |
|---|---|---|
| `applications` | `application_id` PK, `student_id`, `drive_id`, `student_name`, `roll_number`, `branch`, `company_name`, `job_role`, `package_lpa`, `status` (APPLIED / SHORTLISTED / SELECTED / REJECTED / WITHDRAWN), `remarks`, `applied_at`, `updated_at` | UNIQUE (`student_id`, `drive_id`) |
| `placement_records` | `record_id` PK, `student_id` UNIQUE, `student_name`, `roll_number`, `branch`, `graduation_year`, `placed`, `company_name`, `package_lpa`, `registered_at`, `placed_at` | Created from the Kafka event `student-registered`. Updated when an application is SELECTED. Used for reports |

**Why `applications` keeps copies of some data:** the student name, company name and package are copied in when a student applies. That keeps the history correct and lets reports and applicant lists be built without calling other services.

## Main relationships

| Relationship | Kind |
|---|---|
| `users` – `students` | 0..1 : 1 (each student has one login; staff have none) |
| `students` – `notifications` | 1 : N |
| `companies` – `drives` | 1 : N |
| `drives` – `drive_branches` | 1 : N |
| student – `applications` | 1 : N, by ID, across services |
| drive – `applications` | 1 : N, by ID, across services |
| student – `placement_records` | 1 : 1, kept in step by Kafka events |

SQL scripts are in [`../database`](../database).

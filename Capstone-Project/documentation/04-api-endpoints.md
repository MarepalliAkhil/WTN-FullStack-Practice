# 4. REST API Endpoints

All calls from the frontend and Postman go through the gateway: `http://localhost:8080/api/...`. The gateway removes `/api` and forwards to the service.

Swagger UI for each service: `http://localhost:<port>/swagger-ui.html`.

Access: **A** = ADMIN, **F** = FACULTY (faculty / recruiter), **S** = STUDENT. **Public** = no login needed. **Own** = a student can use it only for his or her own data.

## student-service (8081)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Student self-registration (profile + login), publishes `student-registered` |
| POST | `/auth/login` | Public | Login for the browser: sets the JWT HttpOnly cookie |
| POST | `/auth/token` | Public | Login for API tools: returns the JWT in the body |
| POST | `/auth/logout` | Public | Clears the cookie |
| GET | `/auth/me` | A F S | Who is logged in |
| PUT | `/auth/password` | A F S | Change my password (`currentPassword`, `newPassword`) |
| GET | `/students` | A F | List students; filters `branch`, `verificationStatus` |
| GET | `/students/stats` | A F | Counts by verification status (staff dashboard) |
| GET | `/students/{id}` | A F, S own | One student |
| GET | `/students/me` | S | My profile |
| PUT | `/students/me` | S | Update my profile; changing verified details resets it to PENDING; publishes `student-updated` |
| PUT | `/students/{id}/verification` | A F | Verify or reject a profile (remarks required when rejecting); notification + e-mail |
| GET | `/students/me/resumes` | S | My resumes (without the file), the default first |
| POST | `/students/me/resumes` | S | Upload a resume: multipart form, `file` (PDF, ≤ 2 MB) and optional `title`; at most 5 |
| GET | `/students/me/resumes/{id}` | S own | One of my resumes, without the file (used by application-service) |
| PUT | `/students/me/resumes/{id}/default` | S own | Make it my default resume |
| DELETE | `/students/me/resumes/{id}` | S own | Delete a resume (the newest remaining one becomes the default) |
| GET | `/students/me/resumes/{id}/file` | S own | Open the PDF |
| GET | `/students/{studentId}/resumes/{id}/file` | A F | Open an applicant's resume PDF |
| DELETE | `/students/{id}` | A | Delete a student and the login; publishes `student-deleted` |
| GET | `/students/me/eligible-drives` | S | Open drives I am eligible for (calls company-service; circuit breaker) |
| GET | `/notifications/me` | S | My notifications, newest first |
| PUT | `/notifications/{id}/read` | S own | Mark a notification as read |
| PUT | `/notifications/me/read-all` | S | Mark all my notifications as read |
| GET | `/users` | A | All login accounts (never the password hash) |
| POST | `/users` | A | Create a FACULTY or ADMIN account; the person gets an e-mail (without the password) |
| DELETE | `/users/{id}` | A | Delete a FACULTY or ADMIN account (never the main admin `akhimarepalli666@gmail.com`: 400) |
| GET | `/mail/status` | A | Is e-mail on? Sender, server, the reason when it is off, counts |
| POST | `/mail/preview` | A | Who an e-mail would go to (count, test addresses, first names); nothing is sent |
| POST | `/mail/send` | A | Send an e-mail: `audience` STUDENTS (+ `verificationStatus`, `branches`, `graduationYear`), CHOSEN_STUDENTS (`studentIds`) or STAFF; `subject`, `message`, `alsoNotify`; at most 500 people |
| POST | `/mail/test?to=` | A | Send one test e-mail now (to the admin, or `to`) and return Gmail's answer: SENT, FAILED with the reason, NOT SENT or test address |
| POST | `/users/demo-logins` | A | Logins for the demo data (`@example.com` students and recruiters) with `DEMO_PASSWORD`; 400 when it is not set |
| GET | `/mail/campaigns` | A | The admin's e-mails, newest first, with sent / failed / not sent / test-address counts |
| GET | `/mail/log` | A | Every e-mail with its result; filters `to`, `campaignId`, `limit` |

## company-service (8082)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/companies` | A F S | List companies |
| GET | `/companies/{id}` | A F S | One company |
| POST | `/companies` | A | Add a company |
| PUT | `/companies/{id}` | A | Update a company |
| DELETE | `/companies/{id}` | A | Delete a company that has no drives |
| GET | `/drives` | A F S | List drives; filters `status`, `companyId`, `jobType`, `workMode`, `minPackage`, `location`, `q` (search in role, company, skills) |
| GET | `/drives/{id}` | A F S | One drive: job details, package, eligibility, benefits, rounds, questions |
| GET | `/drives/eligible` | A F S | Open drives matching `branch`, `cgpa`, `backlogs`, `graduationYear`, `tenthPercent`, `twelfthPercent` (used by student-service) |
| POST | `/drives` | A | Create a drive (status DRAFT or OPEN) with at least one round. The company: `companyName` (typed; found in any case, or created when new) or `companyId` |
| PUT | `/drives/{id}` | A | Update a drive |
| PUT | `/drives/{id}/status` | A | Change the status; changing to OPEN publishes `drive-published` |
| DELETE | `/drives/{id}` | A | Delete a DRAFT drive |

Every minute, OPEN drives whose last date to apply has passed are set to CLOSED automatically.

## application-service (8083)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/applications/me/feed` | S | Job feed: every OPEN drive with `eligible`, the checklist and my application stage (circuit breaker) |
| GET | `/applications/me/eligibility/{driveId}` | S | The eligibility checklist of one drive for me |
| POST | `/applications` | S | Apply: `driveId`, `resumeId`, `answers` [`questionId`, `answer`]. Every rule is checked (Feign); 400 with the reasons if not eligible or an answer is missing, 409 if already applied, 503 if a needed service is down |
| GET | `/applications/me` | S | My applications with history and the drive's rounds (circuit breaker) |
| PUT | `/applications/{id}/withdraw` | S own | Withdraw before being shortlisted |
| PUT | `/applications/{id}/offer` | S own | Accept or decline my offer (`accept`: true / false); accepting marks me placed |
| GET | `/applications` | A F | Applications; filters `driveId`, `status` |
| GET | `/applications/{id}` | A F, S own | One application with the snapshot, resume and answers |
| GET | `/applications/{id}/history` | A F, S own | Every move: who, when, from, to, remarks |
| PUT | `/applications/{id}/advance` | A F | **One click:** Applied → Round 1 → … → last round → SELECTED (offer); optional `remarks` |
| PUT | `/applications/{id}/reject` | A F | Reject (optional `remarks`) |
| POST | `/applications/bulk` | A F | `applicationIds`, `action` (ADVANCE / REJECT), `remarks`: moves every one that can move, lists the others with the reason |
| GET | `/applications/export?driveId=` | A F | The applicants of a drive as a CSV file (one column per question) |
| GET | `/placement-records` | A F | Placement record of every registered student; filter `placed` |
| POST | `/assistant/chat` | S | The placement assistant: `{"message": "..."}` → `answer`, `suggestions`, `source` (built-in or gemini) |
| GET | `/assistant/status` | any | Whether the optional Gemini AI is switched on |
| GET | `/assistant/skills` | public | The skill catalog: name, other names, what it is used for, a 4-step plan and free resources |
| GET | `/reports/summary` | A F | Totals, placement %, highest and average package, by branch and by company |
| GET | `/reports/drives/{driveId}` | A F | One drive: applications, how many reached / cleared each round, offers accepted / declined |

Every change of an application publishes `application-status-changed` (notification + e-mail to the student).

## Error format (all services)

```json
{ "status": 400, "message": "Validation failed", "fieldErrors": { "cgpa": "CGPA must be between 0 and 10" } }
```

| Status | When |
|---|---|
| 400 | Validation failed, not eligible, missing answer or resume, file not a PDF or too large, move not allowed |
| 401 | Not logged in |
| 403 | Role not allowed |
| 404 | Not found |
| 409 | Duplicate (email, roll number, company name, application), or a record still in use |
| 503 | A needed service is down |

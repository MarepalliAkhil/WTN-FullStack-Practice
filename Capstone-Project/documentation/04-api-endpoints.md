# 4. REST API Endpoints

All calls from the frontend and Postman go through the gateway: `http://localhost:8080/api/...`. The gateway removes `/api` and forwards to the service.

Swagger UI for each service: `http://localhost:<port>/swagger-ui.html`.

Access: **A** = ADMIN, **F** = FACULTY, **S** = STUDENT. **Public** = no login needed. **Own** = a student can use it only for his or her own data.

## student-service (8081)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/auth/register` | Public | Student self-registration (profile + login), publishes `student-registered` |
| POST | `/auth/login` | Public | Login for the browser: sets the JWT HttpOnly cookie |
| POST | `/auth/token` | Public | Login for API tools: returns the JWT in the body |
| POST | `/auth/logout` | Public | Clears the cookie |
| GET | `/auth/me` | A F S | Who is logged in |
| GET | `/students` | A F | List students; filters `branch`, `verificationStatus` |
| GET | `/students/{id}` | A F, S own | One student |
| GET | `/students/me` | S | My profile |
| PUT | `/students/me` | S | Update my profile; academic changes reset it to PENDING and publish `student-updated` |
| PUT | `/students/{id}/verification` | A F | Verify or reject a profile (with remarks); the student is notified |
| DELETE | `/students/{id}` | A | Delete a student and the login; publishes `student-deleted` |
| GET | `/students/me/eligible-drives` | S | Open drives I am eligible for (calls company-service; circuit breaker) |
| GET | `/notifications/me` | S | My notifications, newest first |
| PUT | `/notifications/{id}/read` | S own | Mark a notification as read |
| GET | `/users` | A | All login accounts (never the password hash) |
| POST | `/users` | A | Create a FACULTY or ADMIN account |
| DELETE | `/users/{id}` | A | Delete a FACULTY or ADMIN account |

## company-service (8082)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/companies` | A F S | List companies |
| GET | `/companies/{id}` | A F S | One company |
| POST | `/companies` | A | Add a company |
| PUT | `/companies/{id}` | A | Update a company |
| DELETE | `/companies/{id}` | A | Delete a company that has no drives |
| GET | `/drives` | A F S | List drives; filters `status`, `companyId` |
| GET | `/drives/{id}` | A F S | One drive with its eligibility rules |
| GET | `/drives/eligible` | A F S | Open drives matching `branch`, `cgpa`, `backlogs`, `graduationYear` (used by student-service) |
| POST | `/drives` | A | Create a drive (status DRAFT or OPEN) |
| PUT | `/drives/{id}` | A | Update a drive |
| PUT | `/drives/{id}/status` | A | Change the status; changing to OPEN publishes `drive-published` |
| DELETE | `/drives/{id}` | A | Delete a DRAFT drive |

## application-service (8083)

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/applications` | S | Apply to a drive: eligibility check through Feign; 400 with the reason if not eligible, 409 if already applied, 503 if a needed service is down |
| GET | `/applications/me` | S | My applications, with live drive status (circuit breaker) |
| PUT | `/applications/{id}/withdraw` | S own | Withdraw while APPLIED |
| GET | `/applications` | A F | Applications; filters `driveId`, `status` |
| GET | `/applications/{id}` | A F, S own | One application |
| PUT | `/applications/{id}/status` | A F | Move to SHORTLISTED, SELECTED or REJECTED (with remarks); publishes `application-status-changed` |
| GET | `/placement-records` | A F | Placement record of every registered student; filter `placed` |
| GET | `/reports/summary` | A F | Totals, placement %, highest and average package, by branch and by company |

## Error format (all services)

```json
{ "status": 400, "message": "Validation failed", "fieldErrors": { "cgpa": "CGPA must be between 0 and 10" } }
```

| Status | When |
|---|---|
| 400 | Validation failed, not eligible, or status change not allowed |
| 401 | Not logged in |
| 403 | Role not allowed |
| 404 | Not found |
| 409 | Duplicate (email, roll number, company name, application) |
| 503 | A needed service is down |

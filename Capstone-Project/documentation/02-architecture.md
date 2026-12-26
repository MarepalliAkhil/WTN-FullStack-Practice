# 2. System Architecture

![Architecture](architecture.png)

Diagram source: `architecture.dot` (Graphviz).

## Components

| Component | Port | Technology | Responsibility |
|---|---|---|---|
| `frontend` | 5173 | React 19, Vite, React Router, Axios | User interface for all three roles |
| `api-gateway` | 8080 | Spring Cloud Gateway | Single entry point. Routes `/api/**` to the services through Eureka (`lb://`) |
| `eureka-server` | 8761 | Spring Cloud Netflix Eureka | Service registry. The gateway and all services register here |
| `student-service` | 8081 | Spring Boot, Spring Data JPA, Spring Security, Spring Mail, Kafka | Login and registration (JWT), user accounts and password change, student profiles, verification, resumes (PDF), notifications, **e-mails to candidates** |
| `company-service` | 8082 | Spring Boot, Spring Data JPA, Spring Security, Kafka, Spring scheduling | Companies; drives with job details, package, eligibility rules, benefits, selection rounds and questions; search; automatic closing after the last date |
| `application-service` | 8083 | Spring Boot, Spring Data JPA, Spring Security, OpenFeign, Resilience4J, Kafka | Applications with resume, answers and profile snapshot; eligibility checklist and job feed; one-click round pipeline and bulk moves; offers; history; placement records; reports, drive statistics, CSV export |
| MySQL | 3306 | MySQL 8 | One database per service (database-per-service pattern) |
| Kafka | 9092 | Apache Kafka (Docker) | Events between services |
| Gmail SMTP | 587 (STARTTLS) | Google | Delivers every e-mail from the main admin `akhimarepalli666@gmail.com` to the real inboxes. Signs in with a Google app password from `wipro-local.properties` |

## Communication between services

**Synchronous (OpenFeign + Spring Cloud LoadBalancer, found through Eureka):**

| Call | Purpose | Protection |
|---|---|---|
| application-service → student-service | Read the student's profile (verification, branch, CGPA, backlogs, 10th, 12th, year) for the checklist and the snapshot; check that the chosen resume belongs to the student | Service down → **503** with a clear message (an application is never accepted without the check) |
| application-service → company-service | Read the drive's rules, rounds and questions; list the open drives for the job feed | Applying: same as above. The job feed and "my applications" use a **Resilience4J circuit breaker** with a fallback |
| student-service → company-service | List the drives the student is eligible for | **Resilience4J circuit breaker** with a fallback (empty list + message) |

The caller's JWT is forwarded on every Feign call, so the called service applies the same user's role.

**Asynchronous (Kafka):** see [05-kafka-events.md](05-kafka-events.md).

**E-mail (SMTP):** student-service owns the students' e-mail addresses, so it sends every e-mail: when a student
registers or is verified (its own actions) and when it consumes `drive-published` and `application-status-changed`.
A mail is sent only **after the database transaction commits**, on a background thread, so a slow or unreachable
mail server never slows down or breaks a request; a failure is only logged.

## Security

1. **Login:** the user logs in through `student-service`. Passwords are stored only as **BCrypt** hashes.
2. **Token:** `student-service` issues a **JWT** (HMAC-SHA256, valid 60 minutes) holding the email, the role and, for students, the student ID.
3. **How the token is sent:**
   - **React app:** an **HttpOnly, SameSite=Strict cookie**. JavaScript cannot read it, which protects it from XSS, and other sites cannot send it, which protects against CSRF.
   - **Postman / Swagger:** the token is sent as `Authorization: Bearer <token>`.
4. **Checks in every service:** each service validates the JWT itself with the shared key and applies role rules (`ADMIN`, `FACULTY` = faculty / recruiter, `STUDENT`). A service called directly, bypassing the gateway, is still protected. Ownership is checked too: a student can open only his own resumes and applications.
5. **Answers:** **401** when no valid token is sent, **403** when the role is not allowed.
6. **No secrets in the code:** `JWT_SECRET`, `ADMIN_PASSWORD`, `DB_USERNAME`, `DB_PASSWORD` and the mail login (`MAIL_USERNAME`, `MAIL_PASSWORD`) come from environment variables or `C:\Users\<you>\wipro-local.properties`, outside the repository.
7. **Uploads:** resumes must really be PDFs (the file must start with `%PDF-`), at most 2 MB; file names are cleaned; PDFs are served with `X-Content-Type-Options: nosniff`. CSV export cells that start with `=`, `+`, `-` or `@` get a leading `'`, so Excel never runs them as formulas.

## Resilience

When one microservice is unavailable, everything that does not need it keeps working:

| Service down | Effect |
|---|---|
| company-service | Students can still log in, see their profile, resumes, applications and notifications. The job feed shows a fallback message, "my applications" are shown without the live round details, and new applications get 503 |
| application-service | Students, companies and drives still work |
| Kafka | Requests still succeed and the failed event is logged |
| Mail server | Everything works; the failed e-mail is logged |

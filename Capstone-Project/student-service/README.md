# student-service

Login and registration with **JWT**, user accounts and password change, student placement profiles, profile
verification, **resumes (PDF)**, notifications and **e-mails (Gmail SMTP)** to candidates and recruiters, including
the e-mails the ADMIN writes, with a log of every e-mail.

| | |
|---|---|
| Port | 8081 |
| Database | `placement_student_db` (tables `users`, `students`, `resumes`, `notifications`, `mail_campaigns`, `mail_log`) |
| Swagger UI | http://localhost:8081/swagger-ui.html |
| Kafka produces | `student-registered`, `student-updated`, `student-deleted` |
| Kafka consumes | `drive-published`, `application-status-changed` (notifications + e-mails) |
| Calls | company-service `GET /drives/eligible` through OpenFeign, with the Resilience4J circuit breaker `companyService` |
| Sends e-mails | through Gmail SMTP (`smtp.gmail.com:587`, STARTTLS) from the main admin `akhimarepalli666@gmail.com` |

## Main classes

| Package | Classes |
|---|---|
| `security` | `JwtService` (create and check tokens, HS256), `JwtAuthFilter` (token from the Bearer header or the HttpOnly cookie), `SecurityConfig` (role rules), `PasswordConfig` (BCrypt), `FeignTokenForwarding` |
| `service` | `AuthService` (login, registration, staff accounts + their e-mail, password change, the main admin cannot be deleted), `AdminMailService` (the admin's e-mails: groups, preview, send, results), `StudentService` (profile, re-verification of changed verified details, verification, delete), `ResumeService` (PDF check, 2 MB, at most 5, default resume), `NotificationService` (Kafka → notifications and e-mails), `EligibleDrivesService` (Feign + circuit breaker), `DemoLoginService` (logins for the demo data with `DEMO_PASSWORD`) |
| `mail` | `MailService` (sends after the commit, in the background; writes every result to `mail_log`; never sends to test addresses such as `@example.com`), `MailSettings` (Gmail settings; OFF without the app password), `MailTemplates` (text + HTML of every e-mail) |
| `controller` | `AuthController`, `StudentController`, `ResumeController`, `NotificationController`, `UserController` (also `/users/demo-logins`), `MailController` (`/mail/status`, `/test`, `/preview`, `/send`, `/campaigns`, `/log`: ADMIN only) |
| `config` | `MainAdmin` (the permanent main admin), `AdminAccountCreator` (creates it at start-up from `ADMIN_PASSWORD`) |

Endpoints and roles: [../documentation/04-api-endpoints.md](../documentation/04-api-endpoints.md#student-service-8081).

## E-mails sent

| When | Subject |
|---|---|
| Registration | Welcome to the University Placement Portal (the student) and New registration: *name (roll)* (every recruiter and admin, to verify it) |
| Every sign-in (any role) | New sign-in to your placement portal account (`MAIL_SIGN_IN_ALERTS=false` stops it) |
| Password change | Your password was changed |
| ADMIN → E-mails → Send a test e-mail | Test e-mail from the University Placement Portal (sent at once; the page shows Gmail's answer) |
| Verification | Your placement profile is verified / Your placement profile needs changes |
| `drive-published` (eligible, verified students) | New drive: *company - role* |
| `application-status-changed` | Application received / Shortlisted / Next round / Offer / Application update (rejected) / Application withdrawn / Offer accepted / Offer declined |
| New FACULTY / RECRUITER or ADMIN account | Your account on the University Placement Portal (never the password) |
| ADMIN → E-mails page | The admin's own subject and message; one personal copy per person, replies go to the admin |

Every e-mail is written to `mail_log` as SENT, FAILED (with the reason), NOT SENT (e-mail off) or TEST ADDRESS.

## Settings (never in the code)

Put these in `C:\Users\<you>\wipro-local.properties`, or set them as environment variables:

| Name | Meaning |
|---|---|
| `DB_USERNAME`, `DB_PASSWORD` | MySQL login |
| `JWT_SECRET` | Signing key, at least 32 characters, the **same in all three services**. The service refuses to start without it |
| `ADMIN_PASSWORD` | Password of the main admin, used once when the account is created. Optional: `ADMIN_EMAIL`, default `akhimarepalli666@gmail.com` |
| `KAFKA_BOOTSTRAP_SERVERS` | Optional, default `localhost:9092` |
| `MAIL_PASSWORD` | The 16-letter **Google app password** of the Gmail account. Without it e-mail is OFF |
| `MAIL_USERNAME`, `MAIL_FROM` | Optional, default the main admin's address |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_SMTP_AUTH`, `MAIL_STARTTLS` | Optional, default `smtp.gmail.com`, `587`, `true`, `true` |
| `MAIL_MAX_RECIPIENTS` | Optional, the most people one admin e-mail can go to, default 500 (Gmail's daily limit) |
| `MAIL_ENABLED` | Optional, `false` switches e-mails off |
| `DEMO_PASSWORD` | Optional, the password of the demo logins (Admin → Users → Create demo logins, for `database/05-demo-data-large.sql`) |
| `PORTAL_URL` | Optional, the link in every e-mail, default `http://localhost:5173` |

## Run and test

```
cd Capstone-Project\student-service
mvnw.cmd spring-boot:run
mvnw.cmd test
```

`mvnw.cmd test` runs 80 tests and needs no database, Eureka, Kafka or mail server.

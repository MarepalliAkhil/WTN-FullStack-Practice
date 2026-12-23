# 1. Project Introduction and Problem Statement

## Project

**University Placement Management System (UPMS)**: a web application that runs a university's campus placement process from start to finish. That covers student registration and verification, company and placement-drive management, eligibility checks, applications, interview status tracking, notifications and placement reports.

## Problem statement

In many universities, campus placements are still handled with spreadsheets, e-mail and notice boards.

- **Students** do not know which drives they are eligible for, miss deadlines, and cannot see the status of their applications.
- **The placement office** checks eligibility (branch, CGPA, backlogs, graduation year) by hand for every drive. This is slow and error-prone.
- **Faculty coordinators** cannot easily verify student details or track shortlisted and selected students.
- **Management** has no up-to-date view of placement statistics: how many students are placed, per branch, the highest and average package.

## Objectives

1. Give each student one place to keep a placement profile, see only the drives they are eligible for, apply, and track every application.
2. Let the placement office publish companies and drives with eligibility rules, and have the system enforce those rules automatically.
3. Let faculty coordinators verify student profiles and move applications through the selection pipeline.
4. Notify students automatically when a matching drive is published or their application status changes.
5. Show live placement reports.
6. Keep the system secure: login with JWT, role-based access, no passwords or keys in the source code.

## Users and roles

| Role | Real-world user | Main tasks |
|---|---|---|
| **ADMIN** | Placement Officer (Training & Placement Office) | Manage companies and placement drives, open and close drives, manage user accounts, view all reports |
| **FACULTY** | Placement Coordinator | Verify or reject student profiles, view applicants of a drive, shortlist, select or reject applications, view reports |
| **STUDENT** | Final-year student | Register, maintain the profile (CGPA, backlogs, skills, resume link), view eligible drives, apply or withdraw, track application status, read notifications |

## Main workflow

1. A student **registers** (profile + login account). The profile starts as **PENDING**.
2. A faculty coordinator **verifies** the profile (VERIFIED or REJECTED, with remarks).
3. The placement officer adds a **company** and publishes a **drive**. A drive has:
   - job role, job type and package
   - allowed branches, minimum CGPA, maximum backlogs and graduation year
   - last date to apply

   Eligible students are notified through Kafka.
4. A verified student sees the **eligible drives** and **applies**. The system checks every eligibility rule and refuses the application with a clear reason if one fails.
5. The coordinator moves the application **APPLIED → SHORTLISTED → SELECTED**, or **REJECTED**. The student is notified at every change.
6. A **SELECTED** student is marked **placed**. **Reports** show placement statistics by branch and by company.

## Business rules

- **Who can apply:** only **VERIFIED** students, and only to **OPEN** drives, on or before the last date.
- **Eligibility:** the student's branch must be in the drive's branches, CGPA ≥ minimum CGPA, backlogs ≤ maximum backlogs, and the graduation year must match.
- **No duplicates:** a student can apply to a drive only once.
- **After an offer:** a student who is already **placed** (selected for a full-time job) cannot apply to more drives.
- **Allowed status changes:**
  - APPLIED → SHORTLISTED, REJECTED or WITHDRAWN (only the student can withdraw)
  - SHORTLISTED → SELECTED or REJECTED
  - SELECTED, REJECTED and WITHDRAWN are final.
- **Profile edits:** if a student changes academic details (branch, CGPA, backlogs, graduation year), the profile goes back to **PENDING** until it is verified again.

## Scope

**In scope:**
- Web application (React)
- Spring Boot microservices
- MySQL
- Kafka notifications
- JWT security
- Reports

**Out of scope:**
- Online tests and interview video calls
- Resume file storage (a resume link is stored instead)
- E-mail or SMS delivery (notifications are shown inside the application)

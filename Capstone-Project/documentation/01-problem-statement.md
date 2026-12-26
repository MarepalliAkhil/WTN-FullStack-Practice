# 1. Project Introduction and Problem Statement

## Project

**University Placement Management System (UPMS)**: a web application that runs a university's campus placement
process from start to finish, in the style of placement portals such as Superset. It covers:
- student registration, profile verification and resumes
- companies and placement drives with eligibility rules, benefits and selection rounds
- eligibility checks shown as a checklist
- applications with a resume and the company's questions
- moving candidates through the rounds, offers, and the history of every step
- notifications and e-mails to the candidates
- placement reports

## Problem statement

In many universities, campus placements are still handled with spreadsheets, e-mail and notice boards.

- **Students** do not know which drives they are eligible for or why they are not, miss deadlines, send the wrong resume, and cannot see where they stand in the selection process.
- **The placement office** checks eligibility (branch, CGPA, backlogs, 10th and 12th marks, graduation year) by hand for every drive. This is slow and error-prone.
- **Faculty and recruiters** keep shortlists in spreadsheets, move candidates from round to round by e-mail, and lose track of who moved whom and when.
- **Management** has no up-to-date view of placement statistics: how many students are placed, per branch, the highest and average package, how many cleared each round.

## Objectives

1. Give each student one place to keep a placement profile and several resumes, see every job with an Eligible / Not eligible tag and a checklist of the rules, apply, and follow every application on a timeline.
2. Let the placement office publish drives with full job details, package, eligibility rules, benefits, selection rounds and application questions, and have the system enforce the rules automatically.
3. Let faculty / recruiters verify student profiles and move candidates to the next round with one click, one by one or many at once, with a full history.
4. Inform students automatically, in the application and by e-mail, when a matching drive is published and at every step of their applications.
5. Show live placement reports and per-drive statistics, and export applicants to Excel (CSV).
6. Keep the system secure: login with JWT, role-based access, no passwords or keys in the source code.

## Users and roles

| Role | Real-world user | Main tasks |
|---|---|---|
| **ADMIN** | Placement office (Training & Placement Office) | Manage companies and drives (create, publish, close, complete), user accounts, everything FACULTY can do, all reports |
| **FACULTY** | Faculty / Recruiter (one role: the person who verifies students and runs the selection rounds) | Verify or reject student profiles; see the applicants of a drive with their resumes and answers; move candidates to the next round with one click, or reject them, one by one or in bulk; export applicants; reports |
| **STUDENT** | Final-year student | Register; keep the profile (with 10th and 12th %) and up to 5 resumes; see job posts and the eligibility checklist; apply with a resume and answers; follow the timeline; accept or decline offers; read notifications and e-mails |

## Main workflow

1. A student **registers** (profile + login account). The profile starts as **PENDING**. The student uploads one or more **resumes** (PDF).
2. A faculty / recruiter **verifies** the profile (VERIFIED or REJECTED, with remarks). A verified student gets the **✔ Verified** tag.
3. The placement office adds a **company** and publishes a **drive**:
   - job details: role, type (full-time, internship, internship + PPO), location, work mode, openings, joining date, description
   - package: CTC, base salary, stipend, joining bonus, bond
   - eligibility: branches, graduation year, minimum CGPA, maximum active backlogs, minimum 10th and 12th %, skills wanted, whether placed students may apply
   - benefits, the **selection rounds** in order (for example Online test → Technical interview → HR interview), the **questions** of the application form, whether a resume is required
   - last date to apply

   Every eligible verified student gets a notification (Kafka) and an e-mail.
4. A student sees the drive in **Jobs**, opens it and reads the **eligibility checklist**: every rule, what it needs, what the student has, ✔ or ✖ with the reason.
5. An eligible student **applies**: chooses one of the saved resumes from a drop-down **or uploads a new one**, answers the company's questions and confirms the details. The system checks every rule again and stores a **snapshot** of the profile with the application.
6. The faculty / recruiter moves the application with **one click** per step: **Applied → Round 1 → Round 2 → … → Selected (offer)**, or **Rejected** at any step. Many candidates can be moved at once. Each step is recorded in the **history** and the student gets a notification and an e-mail.
7. The student **accepts or declines** the offer. Accepting a full-time or internship + PPO offer marks the student as **placed**.
8. Drives **close automatically** after the last date to apply. **Reports**, per-drive statistics and the CSV export show the results.

## Business rules

- **Who can apply:** only **VERIFIED** students, and only to **OPEN** drives, on or before the last date.
- **Eligibility:** branch in the drive's branches, the same graduation year, CGPA ≥ minimum CGPA, active backlogs ≤ maximum, 10th % and 12th % ≥ the drive's minimums (when the drive sets them).
- **Placement policy (dream offer):** a student who has **accepted** a full-time (or internship + PPO) offer can apply only to drives that allow placed students **and** pay more than the accepted offer.
- **Resume:** required unless the drive says otherwise; it must be one of the student's own resumes. A resume is a PDF of at most 2 MB; a student keeps at most 5.
- **Questions:** required questions must be answered; a Yes/No question takes Yes or No; a choice question takes one of its options.
- **No duplicates:** a student can apply to a drive only once.
- **The selection process:**
  - APPLIED → Round 1 (IN_PROCESS) → Round 2 … → the last round → SELECTED (offer PENDING)
  - APPLIED or IN_PROCESS → REJECTED (by faculty / admin)
  - APPLIED → WITHDRAWN (only the student, before being shortlisted)
  - SELECTED: the student ACCEPTS or DECLINES the offer once. REJECTED and WITHDRAWN are final.
- **Snapshot:** the application keeps a copy of the profile and the resume used, so later profile changes do not change what the company received.
- **Profile edits:** after verification, changing verified details (name, branch, graduation year, CGPA, backlogs, 10th or 12th %) sends the profile back to **PENDING** until it is verified again. Roll number and e-mail never change.

## Scope

**In scope:**
- Web application (React)
- Spring Boot microservices, MySQL
- Kafka events and in-application notifications
- E-mails to the real inboxes of candidates and recruiters through Gmail SMTP: automatic e-mails at every step, and e-mails the admin writes to a chosen group, with a log of every e-mail
- A placement assistant for students that answers from the portal's own data: open jobs and eligibility, applications and rounds, statistics, the skills companies ask for and how to learn them (optionally Google Gemini for other questions)
- A skills match on every drive page, skill suggestions in the profile, and the company typed by name in the drive form
- A large demo data set (30 companies, 60 drives, 180 students, about 850 applications) with demo logins
- Resume files (PDF) stored in the database
- JWT security
- Reports, drive statistics and CSV export

**Out of scope:**
- Online tests and interview video calls (rounds are recorded, not conducted, in the system)
- SMS and mobile push notifications

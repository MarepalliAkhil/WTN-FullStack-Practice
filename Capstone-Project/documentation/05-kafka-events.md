# 5. Kafka Events

Kafka runs from `docker-compose.yml` on port 9092.

**Message format:** JSON, with the key = the student ID. All events of one student therefore go to the same partition, in order.

**Topics:** created at start-up, 3 partitions each.

**When events are sent:** only **after** the database transaction commits, so an event is never sent for data that was rolled back.

**If Kafka is down:** the request still succeeds and the producer logs the failed event.

| Topic | Producer | Consumer | Payload | What the consumer does |
|---|---|---|---|---|
| `student-registered` | student-service | application-service | `studentId, fullName, rollNumber, branch, graduationYear, registeredAt` | Creates the student's `placement_record` (not placed) |
| `student-updated` | student-service | application-service | `studentId, fullName, rollNumber, branch, graduationYear, updatedAt` | Updates the copy in `placement_records` |
| `student-deleted` | student-service | application-service | `studentId, deletedAt` | Deletes the student's applications and placement record |
| `drive-published` | company-service | student-service | `driveId, companyName, jobRole, jobType, packageLpa, jobLocation, branches, minCgpa, maxBacklogs, graduationYear, minTenthPercent, minTwelfthPercent, lastDateToApply, publishedAt` | Creates a notification **and sends an e-mail** to every **verified, eligible** student (branch, CGPA, backlogs, batch, 10th and 12th %) |
| `application-status-changed` | application-service | student-service | `applicationId, studentId, driveId, companyName, jobRole, oldStatus, newStatus, roundNo, roundName, totalRounds, roundDate, venue, packageLpa, resumeTitle, remarks, changedBy, changedAt` | Creates a notification **and sends an e-mail** to the student |

`newStatus` values: `APPLIED`, `IN_PROCESS` (moved to round `roundNo`), `SELECTED` (offer), `REJECTED`, `WITHDRAWN`,
`OFFER_ACCEPTED`, `OFFER_DECLINED`.

**Notification examples:**
- "New drive: Infosys - Systems Engineer (6.5 LPA, full-time). You are eligible. Apply by 31 Jan 2027."
- "Good news! You are shortlisted for Infosys - Systems Engineer. Next: Round 1 - Online test on 7 Feb 2027."
- "You cleared the previous round of Infosys - Systems Engineer. Next: Round 2 - Technical interview on 8 Feb 2027."
- "Congratulations! You are SELECTED at Wipro - Project Engineer (7 LPA). Accept or decline the offer in My applications."

**E-mails:** the same events produce an e-mail with the subject "New drive: …", "Application received: …",
"Shortlisted: …", "Next round: …", "Offer: …", "Application update: …" (rejected), "Offer accepted: …".
Each mail has a plain-text and an HTML part and a button to the portal. Registration ("Welcome to the University
Placement Portal") and verification ("Your placement profile is verified" / "…needs changes") are e-mailed
directly by student-service.

**Handling an event delivered twice:** the consumers check first, for example "placement record already exists", so a repeated event does nothing the second time.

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
| `drive-published` | company-service | student-service | `driveId, companyName, jobRole, jobType, packageLpa, branches, minCgpa, maxBacklogs, graduationYear, lastDateToApply, publishedAt` | Creates a notification for every **verified, eligible** student |
| `application-status-changed` | application-service | student-service | `applicationId, studentId, driveId, companyName, jobRole, oldStatus, newStatus, packageLpa, remarks, changedAt` | Creates a notification for the student |

**Notification examples:**
- "New drive: Infosys - Systems Engineer (6.5 LPA). You are eligible. Apply by 10 Jan 2027."
- "Your application for TCS - Developer is now SHORTLISTED."
- "Congratulations! You are SELECTED at Wipro - Project Engineer (7 LPA)."

**Handling an event delivered twice:** the consumers check first, for example "placement record already exists", so a repeated event does nothing the second time.

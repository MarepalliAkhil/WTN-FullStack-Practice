-- University Placement Management System - report queries (run after 03-sample-data.sql)
-- Each query reads one service's database, the same way the services do (no joins across services).

-- Q1. Placement percentage by branch (application-service data)
SELECT branch,
       COUNT(*) AS registered,
       SUM(placed) AS placed,
       ROUND(100 * SUM(placed) / COUNT(*), 2) AS placement_percentage
FROM placement_application_db.placement_records
GROUP BY branch
ORDER BY branch;

-- Q2. Highest and average package of placed students
SELECT COUNT(*) AS placed_students, MAX(package_lpa) AS highest_lpa, ROUND(AVG(package_lpa), 2) AS average_lpa
FROM placement_application_db.placement_records
WHERE placed = 1;

-- Q3. Offers by company (SELECTED applications) and how many were accepted
SELECT company_name, COUNT(*) AS offers, SUM(offer_status = 'ACCEPTED') AS accepted, MAX(package_lpa) AS highest_lpa
FROM placement_application_db.applications
WHERE status = 'SELECTED'
GROUP BY company_name
ORDER BY offers DESC, company_name;

-- Q4. The selection pipeline: applications per drive, status and round
SELECT company_name, job_role, status, current_round, current_round_name, COUNT(*) AS applications
FROM placement_application_db.applications
GROUP BY company_name, job_role, status, current_round, current_round_name
ORDER BY company_name, current_round, status;

-- Q5. Open drives with their eligibility rules (company-service data)
SELECT d.drive_id, c.name AS company, d.job_role, d.package_lpa, d.min_cgpa, d.max_backlogs,
       GROUP_CONCAT(b.branch ORDER BY b.branch) AS branches, d.last_date_to_apply
FROM placement_company_db.drives d
JOIN placement_company_db.companies c ON c.company_id = d.company_id
JOIN placement_company_db.drive_branches b ON b.drive_id = d.drive_id
WHERE d.status = 'OPEN'
GROUP BY d.drive_id, c.name, d.job_role, d.package_lpa, d.min_cgpa, d.max_backlogs, d.last_date_to_apply
ORDER BY d.last_date_to_apply;

-- Q6. Verified students eligible for drive 201 (Infosys): branch, CGPA, backlogs, batch, 10th and 12th rules
SELECT s.roll_number, s.full_name, s.branch, s.cgpa, s.backlogs, s.tenth_percent, s.twelfth_percent
FROM placement_student_db.students s
WHERE s.verification_status = 'VERIFIED'
  AND s.branch IN ('CSE', 'IT', 'ECE', 'EEE')
  AND s.cgpa >= 6.5 AND s.backlogs <= 0 AND s.graduation_year = 2027
  AND s.tenth_percent >= 60 AND s.twelfth_percent >= 60
ORDER BY s.cgpa DESC;

-- Q7. Students waiting for profile verification
SELECT roll_number, full_name, branch, cgpa, created_at
FROM placement_student_db.students
WHERE verification_status = 'PENDING'
ORDER BY created_at;

-- Q8. The selection process (rounds) of every drive, in order
SELECT c.name AS company, d.job_role, r.round_no, r.name AS round_name, r.mode, r.round_date
FROM placement_company_db.drive_rounds r
JOIN placement_company_db.drives d ON d.drive_id = r.drive_id
JOIN placement_company_db.companies c ON c.company_id = d.company_id
ORDER BY d.drive_id, r.round_no;

-- Q9. The full history of one application (application 301): who moved it, when, from which stage to which
SELECT changed_at, from_stage, to_stage, changed_by, remarks
FROM placement_application_db.application_history
WHERE application_id = 301
ORDER BY changed_at, history_id;

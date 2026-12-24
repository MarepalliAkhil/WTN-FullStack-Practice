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

-- Q3. Offers by company (SELECTED applications)
SELECT company_name, COUNT(*) AS offers, MAX(package_lpa) AS highest_lpa
FROM placement_application_db.applications
WHERE status = 'SELECTED'
GROUP BY company_name
ORDER BY offers DESC, company_name;

-- Q4. Applications per drive and status (the selection pipeline)
SELECT company_name, job_role, status, COUNT(*) AS applications
FROM placement_application_db.applications
GROUP BY company_name, job_role, status
ORDER BY company_name, status;

-- Q5. Open drives with their eligibility rules (company-service data)
SELECT d.drive_id, c.name AS company, d.job_role, d.package_lpa, d.min_cgpa, d.max_backlogs,
       GROUP_CONCAT(b.branch ORDER BY b.branch) AS branches, d.last_date_to_apply
FROM placement_company_db.drives d
JOIN placement_company_db.companies c ON c.company_id = d.company_id
JOIN placement_company_db.drive_branches b ON b.drive_id = d.drive_id
WHERE d.status = 'OPEN'
GROUP BY d.drive_id, c.name, d.job_role, d.package_lpa, d.min_cgpa, d.max_backlogs, d.last_date_to_apply
ORDER BY d.last_date_to_apply;

-- Q6. Verified students eligible for drive 201 (Infosys): branch, CGPA, backlogs and batch rules
SELECT s.roll_number, s.full_name, s.branch, s.cgpa, s.backlogs
FROM placement_student_db.students s
WHERE s.verification_status = 'VERIFIED'
  AND s.branch IN ('CSE', 'IT', 'ECE', 'EEE')
  AND s.cgpa >= 6.5 AND s.backlogs <= 0 AND s.graduation_year = 2027
ORDER BY s.cgpa DESC;

-- Q7. Students waiting for profile verification
SELECT roll_number, full_name, branch, cgpa, created_at
FROM placement_student_db.students
WHERE verification_status = 'PENDING'
ORDER BY created_at;

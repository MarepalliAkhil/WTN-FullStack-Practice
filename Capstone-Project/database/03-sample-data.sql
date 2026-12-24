-- University Placement Management System - sample data for the demo (optional)
-- Run AFTER the services have started once (they create the tables), for example in MySQL Workbench.
-- Uses high id numbers (students 1001+, companies 101+, drives 201+, applications 301+) so it never
-- clashes with records created in the application. INSERT IGNORE: running it twice changes nothing.
-- No login accounts are created here (no passwords in the repository): these sample students appear
-- in lists and reports; real students register in the application.
-- Dates: open drives close at the end of January 2027; change them if you run the demo later.

-- ---------- placement_company_db ----------
INSERT IGNORE INTO placement_company_db.companies (company_id, name, industry, website, location, description, created_at) VALUES
 (101, 'Infosys', 'IT Services', 'https://www.infosys.com', 'Bengaluru', 'Global IT services and consulting company', NOW()),
 (102, 'TCS', 'IT Services', 'https://www.tcs.com', 'Mumbai', 'Tata Consultancy Services', NOW()),
 (103, 'Wipro', 'IT Services', 'https://www.wipro.com', 'Bengaluru', 'Technology services and consulting', NOW()),
 (104, 'Amazon', 'E-commerce and Cloud', 'https://www.amazon.jobs', 'Hyderabad', 'Software Development Engineer roles', NOW()),
 (105, 'Accenture', 'Consulting', 'https://www.accenture.com', 'Pune', 'Professional services company', NOW());

INSERT IGNORE INTO placement_company_db.drives (drive_id, company_id, job_role, job_type, package_lpa, job_location, min_cgpa,
  max_backlogs, graduation_year, last_date_to_apply, drive_date, status, description, created_at) VALUES
 (201, 101, 'Systems Engineer', 'FULL_TIME', 6.5, 'Bengaluru', 6.5, 0, 2027, '2027-01-31', '2027-02-07', 'OPEN', 'Online test, technical interview, HR interview', NOW()),
 (202, 102, 'Ninja Developer', 'FULL_TIME', 4.0, 'Chennai', 6.0, 1, 2027, '2027-01-25', '2027-02-01', 'OPEN', 'National Qualifier Test, then interviews', NOW()),
 (203, 103, 'Project Engineer', 'FULL_TIME', 7.0, 'Bengaluru', 7.0, 0, 2027, '2026-12-15', '2026-12-20', 'COMPLETED', 'Elite National Talent Hunt', NOW()),
 (204, 104, 'SDE-1', 'FULL_TIME', 18.0, 'Hyderabad', 8.0, 0, 2027, '2026-12-10', '2026-12-18', 'CLOSED', 'Coding round and three interviews', NOW()),
 (205, 105, 'Associate Software Engineer', 'FULL_TIME', 4.5, 'Pune', 6.0, 2, 2027, '2027-02-15', NULL, 'DRAFT', 'To be announced', NOW());

INSERT IGNORE INTO placement_company_db.drive_branches (drive_id, branch) VALUES
 (201, 'CSE'), (201, 'IT'), (201, 'ECE'), (201, 'EEE'),
 (202, 'CSE'), (202, 'IT'), (202, 'ECE'), (202, 'EEE'), (202, 'MECH'), (202, 'CIVIL'),
 (203, 'CSE'), (203, 'IT'), (203, 'ECE'),
 (204, 'CSE'), (204, 'IT'),
 (205, 'CSE'), (205, 'IT'), (205, 'ECE'), (205, 'EEE'), (205, 'MECH'), (205, 'CIVIL');

-- ---------- placement_student_db ----------
INSERT IGNORE INTO placement_student_db.students (student_id, roll_number, full_name, email, phone, branch, graduation_year,
  cgpa, backlogs, skills, resume_link, verification_status, verification_remarks, created_at, updated_at) VALUES
 (1001, '2300030101', 'Ananya Reddy', 'ananya.reddy@university.edu', '9848012345', 'CSE', 2027, 9.1, 0, 'Java, Spring Boot, React', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1002, '2300030102', 'Karthik Varma', 'karthik.varma@university.edu', '9848012346', 'CSE', 2027, 7.4, 0, 'Python, SQL', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1003, '2300030103', 'Sneha Patel', 'sneha.patel@university.edu', '9848012347', 'IT', 2027, 8.2, 0, 'Java, Angular', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1004, '2300030104', 'Rahul Naidu', 'rahul.naidu@university.edu', '9848012348', 'IT', 2027, 8.8, 0, 'C++, DSA, AWS', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1005, '2300030105', 'Divya Sri', 'divya.sri@university.edu', '9848012349', 'ECE', 2027, 7.9, 0, 'Embedded C, Python', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1006, '2300030106', 'Vamsi Krishna', 'vamsi.krishna@university.edu', '9848012350', 'EEE', 2027, 6.8, 1, 'MATLAB, Java', NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1007, '2300030107', 'Harika Chowdary', 'harika.chowdary@university.edu', '9848012351', 'MECH', 2027, 7.1, 0, 'AutoCAD, Python', NULL, 'PENDING', NULL, NOW(), NOW()),
 (1008, '2300030108', 'Sai Teja', 'sai.teja@university.edu', '9848012352', 'CIVIL', 2027, 6.4, 2, 'STAAD Pro', NULL, 'PENDING', NULL, NOW(), NOW());

-- ---------- placement_application_db ----------
INSERT IGNORE INTO placement_application_db.placement_records (student_id, student_name, roll_number, branch, graduation_year,
  placed, company_name, package_lpa, registered_at, placed_at) VALUES
 (1001, 'Ananya Reddy', '2300030101', 'CSE', 2027, b'1', 'Wipro', 7.0, NOW(), '2026-12-20 16:00:00'),
 (1002, 'Karthik Varma', '2300030102', 'CSE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1003, 'Sneha Patel', '2300030103', 'IT', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1004, 'Rahul Naidu', '2300030104', 'IT', 2027, b'1', 'Amazon', 18.0, NOW(), '2026-12-18 17:30:00'),
 (1005, 'Divya Sri', '2300030105', 'ECE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1006, 'Vamsi Krishna', '2300030106', 'EEE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1007, 'Harika Chowdary', '2300030107', 'MECH', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1008, 'Sai Teja', '2300030108', 'CIVIL', 2027, b'0', NULL, NULL, NOW(), NULL);

INSERT IGNORE INTO placement_application_db.applications (application_id, student_id, drive_id, student_name, roll_number, branch,
  company_name, job_role, job_type, package_lpa, status, remarks, applied_at, updated_at) VALUES
 (301, 1001, 203, 'Ananya Reddy', '2300030101', 'CSE', 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'SELECTED', 'Offer letter issued', '2026-12-05 10:00:00', '2026-12-20 16:00:00'),
 (302, 1002, 203, 'Karthik Varma', '2300030102', 'CSE', 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'REJECTED', 'Did not clear the technical round', '2026-12-05 11:00:00', '2026-12-20 16:00:00'),
 (303, 1003, 203, 'Sneha Patel', '2300030103', 'IT', 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'REJECTED', 'Did not clear the online test', '2026-12-06 09:30:00', '2026-12-12 12:00:00'),
 (304, 1004, 204, 'Rahul Naidu', '2300030104', 'IT', 'Amazon', 'SDE-1', 'FULL_TIME', 18.0, 'SELECTED', 'Cleared all rounds', '2026-12-01 09:00:00', '2026-12-18 17:30:00'),
 (305, 1001, 204, 'Ananya Reddy', '2300030101', 'CSE', 'Amazon', 'SDE-1', 'FULL_TIME', 18.0, 'REJECTED', 'Not selected in the final interview', '2026-12-01 09:15:00', '2026-12-18 17:30:00'),
 (306, 1005, 201, 'Divya Sri', '2300030105', 'ECE', 'Infosys', 'Systems Engineer', 'FULL_TIME', 6.5, 'SHORTLISTED', 'Cleared the online test', '2026-12-21 10:00:00', '2026-12-22 15:00:00'),
 (307, 1003, 201, 'Sneha Patel', '2300030103', 'IT', 'Infosys', 'Systems Engineer', 'FULL_TIME', 6.5, 'APPLIED', NULL, '2026-12-22 11:00:00', '2026-12-22 11:00:00'),
 (308, 1006, 202, 'Vamsi Krishna', '2300030106', 'EEE', 'TCS', 'Ninja Developer', 'FULL_TIME', 4.0, 'APPLIED', NULL, '2026-12-22 12:00:00', '2026-12-22 12:00:00');

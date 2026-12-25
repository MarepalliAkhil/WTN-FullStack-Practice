-- University Placement Management System - sample data for the demo (optional)
-- Run AFTER the services have started once (they create the tables), for example in MySQL Workbench.
-- Uses high id numbers (students 1001+, companies 101+, drives 201+, applications 301+) so it never
-- clashes with records created in the application. INSERT IGNORE: running it twice changes nothing.
-- No login accounts are created here (no passwords in the repository): these sample students appear
-- in lists, the applicants pages and the reports; real students register in the application.
-- Dates: open drives close at the end of January 2027; change them if you run the demo later.

-- ---------- placement_company_db ----------

INSERT IGNORE INTO placement_company_db.companies (company_id, name, industry, website, location, description, created_at) VALUES
 (101, 'Infosys', 'IT Services', 'https://www.infosys.com', 'Bengaluru', 'Global IT services and consulting company', NOW()),
 (102, 'TCS', 'IT Services', 'https://www.tcs.com', 'Mumbai', 'Tata Consultancy Services', NOW()),
 (103, 'Wipro', 'IT Services', 'https://www.wipro.com', 'Bengaluru', 'Technology services and consulting', NOW()),
 (104, 'Amazon', 'E-commerce and Cloud', 'https://www.amazon.jobs', 'Hyderabad', 'Software Development Engineer roles', NOW()),
 (105, 'Accenture', 'Consulting', 'https://www.accenture.com', 'Pune', 'Professional services company', NOW());

INSERT IGNORE INTO placement_company_db.drives (drive_id, company_id, job_role, job_type, job_location, work_mode, openings, joining_date, description, package_lpa, base_salary_lpa, stipend_per_month, joining_bonus, bond_months, min_cgpa, max_backlogs, graduation_year, min_tenth_percent, min_twelfth_percent, required_skills, allow_placed_students, resume_required, last_date_to_apply, drive_date, status, created_at) VALUES
 (201, 101, 'Systems Engineer', 'FULL_TIME', 'Bengaluru', 'ON_SITE', 100, '2027-07-01', 'Design, build and test enterprise applications for global clients. Training at the Mysuru campus.', 6.5, 5.0, NULL, NULL, 12, 6.5, 0, 2027, 60.0, 60.0, 'Java, SQL', b'0', b'1', '2027-01-31', '2027-02-07', 'OPEN', NOW()),
 (202, 102, 'Ninja Developer', 'FULL_TIME', 'Chennai', 'HYBRID', 200, '2027-08-01', 'Application development and maintenance. National Qualifier Test, then interviews.', 4.0, 3.6, NULL, NULL, NULL, 6.0, 1, 2027, NULL, NULL, 'Any programming language', b'0', b'1', '2027-01-25', '2027-02-01', 'OPEN', NOW()),
 (203, 103, 'Project Engineer', 'FULL_TIME', 'Bengaluru', 'ON_SITE', 50, '2027-07-15', 'Elite National Talent Hunt.', 7.0, 6.0, NULL, 75000, 12, 7.0, 0, 2027, 60.0, 60.0, 'Java, Python', b'0', b'1', '2026-12-15', '2026-12-20', 'COMPLETED', NOW()),
 (204, 104, 'SDE-1', 'FULL_TIME', 'Hyderabad', 'ON_SITE', 10, '2027-07-01', 'Build large-scale distributed systems.', 18.0, 14.0, NULL, 200000, NULL, 8.0, 0, 2027, 80.0, 80.0, 'Data structures, algorithms, Java or C++', b'1', b'1', '2026-12-10', '2026-12-18', 'CLOSED', NOW()),
 (205, 105, 'Associate Software Engineer', 'INTERNSHIP_PPO', 'Pune', 'HYBRID', 60, '2027-01-15', 'Six-month internship with a pre-placement offer of 4.5 LPA.', 4.5, NULL, 20000, NULL, NULL, 6.0, 2, 2027, NULL, NULL, NULL, b'0', b'0', '2027-02-15', NULL, 'DRAFT', NOW());

INSERT IGNORE INTO placement_company_db.drive_branches (drive_id, branch) VALUES
 (201, 'CSE'),
 (201, 'IT'),
 (201, 'ECE'),
 (201, 'EEE'),
 (202, 'CSE'),
 (202, 'IT'),
 (202, 'ECE'),
 (202, 'EEE'),
 (202, 'MECH'),
 (202, 'CIVIL'),
 (203, 'CSE'),
 (203, 'IT'),
 (203, 'ECE'),
 (204, 'CSE'),
 (204, 'IT'),
 (205, 'CSE'),
 (205, 'IT'),
 (205, 'ECE'),
 (205, 'EEE'),
 (205, 'MECH'),
 (205, 'CIVIL');

INSERT IGNORE INTO placement_company_db.drive_benefits (drive_id, benefit) VALUES
 (201, 'Health insurance'),
 (201, 'Relocation support'),
 (201, 'Learning budget'),
 (202, 'Health insurance'),
 (202, 'Transport'),
 (203, 'Health insurance'),
 (203, 'Joining bonus'),
 (204, 'Health insurance'),
 (204, 'Relocation support'),
 (204, 'Joining bonus'),
 (204, 'Stock options'),
 (205, 'Work from home');

INSERT IGNORE INTO placement_company_db.drive_rounds (round_id, drive_id, round_no, name, mode, round_date, venue) VALUES
 (2011, 201, 1, 'Online test', 'ONLINE', '2027-02-07', NULL),
 (2012, 201, 2, 'Technical interview', 'OFFLINE', '2027-02-08', 'Seminar hall, Block C'),
 (2013, 201, 3, 'HR interview', 'OFFLINE', '2027-02-08', 'Seminar hall, Block C'),
 (2021, 202, 1, 'National Qualifier Test', 'ONLINE', '2027-02-01', NULL),
 (2022, 202, 2, 'Technical and HR interview', 'OFFLINE', '2027-02-03', 'Placement cell'),
 (2031, 203, 1, 'Online assessment', 'ONLINE', '2026-12-12', NULL),
 (2032, 203, 2, 'Technical interview', 'OFFLINE', '2026-12-18', 'Seminar hall, Block A'),
 (2033, 203, 3, 'HR interview', 'OFFLINE', '2026-12-19', 'Seminar hall, Block A'),
 (2041, 204, 1, 'Coding round', 'ONLINE', '2026-12-12', NULL),
 (2042, 204, 2, 'Technical interview 1', 'ONLINE', '2026-12-15', NULL),
 (2043, 204, 3, 'Technical interview 2', 'ONLINE', '2026-12-16', NULL),
 (2044, 204, 4, 'Bar raiser', 'ONLINE', '2026-12-17', NULL),
 (2051, 205, 1, 'Aptitude test', 'ONLINE', NULL, NULL),
 (2052, 205, 2, 'Interview', 'ONLINE', NULL, NULL);

INSERT IGNORE INTO placement_company_db.drive_questions (question_id, drive_id, question_no, text, type, options, required) VALUES
 (2011, 201, 1, 'Are you open to relocating to any Infosys location?', 'YES_NO', NULL, b'1'),
 (2012, 201, 2, 'Preferred work location', 'CHOICE', 'Bengaluru|Mysuru|Pune|Any', b'0'),
 (2021, 202, 1, 'Why do you want to join TCS?', 'TEXT', NULL, b'1'),
 (2041, 204, 1, 'Link to your best project (GitHub or portfolio)', 'TEXT', NULL, b'1');


-- ---------- placement_student_db ----------

INSERT IGNORE INTO placement_student_db.students (student_id, roll_number, full_name, email, phone, branch, graduation_year, cgpa, backlogs, tenth_percent, twelfth_percent, skills, resume_link, linkedin_url, github_url, verification_status, verification_remarks, created_at, updated_at) VALUES
 (1001, '2300030101', 'Ananya Reddy', 'ananya.reddy@example.com', '9848012345', 'CSE', 2027, 9.1, 0, 95.0, 93.4, 'Java, Spring Boot, React', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1002, '2300030102', 'Karthik Varma', 'karthik.varma@example.com', '9848012346', 'CSE', 2027, 7.4, 0, 82.0, 78.5, 'Python, SQL', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1003, '2300030103', 'Sneha Patel', 'sneha.patel@example.com', '9848012347', 'IT', 2027, 8.2, 0, 90.0, 88.0, 'Java, Angular', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1004, '2300030104', 'Rahul Naidu', 'rahul.naidu@example.com', '9848012348', 'IT', 2027, 8.8, 0, 92.5, 90.2, 'C++, DSA, AWS', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1005, '2300030105', 'Divya Sri', 'divya.sri@example.com', '9848012349', 'ECE', 2027, 7.9, 0, 85.0, 81.0, 'Embedded C, Python', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1006, '2300030106', 'Vamsi Krishna', 'vamsi.krishna@example.com', '9848012350', 'EEE', 2027, 6.8, 1, 74.0, 70.5, 'MATLAB, Java', NULL, NULL, NULL, 'VERIFIED', 'Checked with the marks memo', NOW(), NOW()),
 (1007, '2300030107', 'Harika Chowdary', 'harika.chowdary@example.com', '9848012351', 'MECH', 2027, 7.1, 0, 80.0, 76.0, 'AutoCAD, Python', NULL, NULL, NULL, 'PENDING', NULL, NOW(), NOW()),
 (1008, '2300030108', 'Sai Teja', 'sai.teja@example.com', '9848012352', 'CIVIL', 2027, 6.4, 2, 68.0, 65.0, 'STAAD Pro', NULL, NULL, NULL, 'PENDING', NULL, NOW(), NOW());


-- ---------- placement_application_db ----------

INSERT IGNORE INTO placement_application_db.placement_records (student_id, student_name, roll_number, branch, graduation_year, placed, company_name, package_lpa, registered_at, placed_at) VALUES
 (1001, 'Ananya Reddy', '2300030101', 'CSE', 2027, b'1', 'Wipro', 7.0, NOW(), '2026-12-20 16:30:00'),
 (1002, 'Karthik Varma', '2300030102', 'CSE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1003, 'Sneha Patel', '2300030103', 'IT', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1004, 'Rahul Naidu', '2300030104', 'IT', 2027, b'1', 'Amazon', 18.0, NOW(), '2026-12-18 18:00:00'),
 (1005, 'Divya Sri', '2300030105', 'ECE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1006, 'Vamsi Krishna', '2300030106', 'EEE', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1007, 'Harika Chowdary', '2300030107', 'MECH', 2027, b'0', NULL, NULL, NOW(), NULL),
 (1008, 'Sai Teja', '2300030108', 'CIVIL', 2027, b'0', NULL, NULL, NOW(), NULL);

INSERT IGNORE INTO placement_application_db.applications (application_id, student_id, drive_id, student_name, roll_number, email, phone, branch, graduation_year, cgpa, backlogs, tenth_percent, twelfth_percent, skills, resume_id, resume_title, company_name, job_role, job_type, package_lpa, status, current_round, current_round_name, offer_status, offer_responded_at, remarks, applied_at, updated_at) VALUES
 (301, 1001, 203, 'Ananya Reddy', '2300030101', 'ananya.reddy@example.com', '9848012345', 'CSE', 2027, 9.1, 0, 95.0, 93.4, 'Java, Spring Boot, React', NULL, NULL, 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'SELECTED', 3, 'HR interview', 'ACCEPTED', '2026-12-20 16:30:00', 'Offer letter issued', '2026-12-05 10:00:00', '2026-12-20 16:30:00'),
 (302, 1002, 203, 'Karthik Varma', '2300030102', 'karthik.varma@example.com', '9848012346', 'CSE', 2027, 7.4, 0, 82.0, 78.5, 'Python, SQL', NULL, NULL, 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'REJECTED', 2, 'Technical interview', NULL, NULL, 'Did not clear the technical round', '2026-12-05 11:00:00', '2026-12-18 17:00:00'),
 (303, 1003, 203, 'Sneha Patel', '2300030103', 'sneha.patel@example.com', '9848012347', 'IT', 2027, 8.2, 0, 90.0, 88.0, 'Java, Angular', NULL, NULL, 'Wipro', 'Project Engineer', 'FULL_TIME', 7.0, 'REJECTED', 1, 'Online assessment', NULL, NULL, 'Did not clear the online assessment', '2026-12-06 09:30:00', '2026-12-13 12:00:00'),
 (304, 1004, 204, 'Rahul Naidu', '2300030104', 'rahul.naidu@example.com', '9848012348', 'IT', 2027, 8.8, 0, 92.5, 90.2, 'C++, DSA, AWS', NULL, NULL, 'Amazon', 'SDE-1', 'FULL_TIME', 18.0, 'SELECTED', 4, 'Bar raiser', 'ACCEPTED', '2026-12-18 18:00:00', 'Cleared all rounds', '2026-12-01 09:00:00', '2026-12-18 18:00:00'),
 (305, 1001, 204, 'Ananya Reddy', '2300030101', 'ananya.reddy@example.com', '9848012345', 'CSE', 2027, 9.1, 0, 95.0, 93.4, 'Java, Spring Boot, React', NULL, NULL, 'Amazon', 'SDE-1', 'FULL_TIME', 18.0, 'REJECTED', 4, 'Bar raiser', NULL, NULL, 'Not selected in the final interview', '2026-12-01 09:15:00', '2026-12-17 19:00:00'),
 (306, 1005, 201, 'Divya Sri', '2300030105', 'divya.sri@example.com', '9848012349', 'ECE', 2027, 7.9, 0, 85.0, 81.0, 'Embedded C, Python', NULL, NULL, 'Infosys', 'Systems Engineer', 'FULL_TIME', 6.5, 'IN_PROCESS', 2, 'Technical interview', NULL, NULL, 'Cleared the online test', '2026-12-21 10:00:00', '2026-12-22 15:00:00'),
 (307, 1003, 201, 'Sneha Patel', '2300030103', 'sneha.patel@example.com', '9848012347', 'IT', 2027, 8.2, 0, 90.0, 88.0, 'Java, Angular', NULL, NULL, 'Infosys', 'Systems Engineer', 'FULL_TIME', 6.5, 'APPLIED', 0, NULL, NULL, NULL, NULL, '2026-12-22 11:00:00', '2026-12-22 11:00:00'),
 (308, 1006, 202, 'Vamsi Krishna', '2300030106', 'vamsi.krishna@example.com', '9848012350', 'EEE', 2027, 6.8, 1, 74.0, 70.5, 'MATLAB, Java', NULL, NULL, 'TCS', 'Ninja Developer', 'FULL_TIME', 4.0, 'APPLIED', 0, NULL, NULL, NULL, NULL, '2026-12-22 12:00:00', '2026-12-22 12:00:00');

INSERT IGNORE INTO placement_application_db.application_answers (answer_id, application_id, question_id, question_no, question_text, answer) VALUES
 (3061, 306, 2011, 1, 'Are you open to relocating to any Infosys location?', 'Yes'),
 (3062, 306, 2012, 2, 'Preferred work location', 'Mysuru'),
 (3071, 307, 2011, 1, 'Are you open to relocating to any Infosys location?', 'Yes'),
 (3081, 308, 2021, 1, 'Why do you want to join TCS?', 'To work on large projects and keep learning new technologies.'),
 (3041, 304, 2041, 1, 'Link to your best project (GitHub or portfolio)', 'https://github.com/rahul-naidu/distributed-cache'),
 (3051, 305, 2041, 1, 'Link to your best project (GitHub or portfolio)', 'https://github.com/ananya-reddy/campus-connect');

INSERT IGNORE INTO placement_application_db.application_history (history_id, application_id, from_stage, to_stage, remarks, changed_by, changed_at) VALUES
 (30001, 301, NULL, 'Applied', NULL, 'ananya.reddy@example.com', '2026-12-05 10:00:00'),
 (30002, 301, 'Applied', 'Round 1: Online assessment', NULL, 'faculty@example.com', '2026-12-11 10:00:00'),
 (30003, 301, 'Round 1: Online assessment', 'Round 2: Technical interview', 'Cleared the online assessment', 'faculty@example.com', '2026-12-13 12:00:00'),
 (30004, 301, 'Round 2: Technical interview', 'Round 3: HR interview', NULL, 'faculty@example.com', '2026-12-18 17:00:00'),
 (30005, 301, 'Round 3: HR interview', 'Selected (offer)', 'Offer letter issued', 'faculty@example.com', '2026-12-20 16:00:00'),
 (30006, 301, 'Selected (offer)', 'Offer accepted', NULL, 'ananya.reddy@example.com', '2026-12-20 16:30:00'),
 (30007, 302, NULL, 'Applied', NULL, 'karthik.varma@example.com', '2026-12-05 11:00:00'),
 (30008, 302, 'Applied', 'Round 1: Online assessment', NULL, 'faculty@example.com', '2026-12-11 10:00:00'),
 (30009, 302, 'Round 1: Online assessment', 'Round 2: Technical interview', NULL, 'faculty@example.com', '2026-12-13 12:00:00'),
 (30010, 302, 'Round 2: Technical interview', 'Rejected', 'Did not clear the technical round', 'faculty@example.com', '2026-12-18 17:00:00'),
 (30011, 303, NULL, 'Applied', NULL, 'sneha.patel@example.com', '2026-12-06 09:30:00'),
 (30012, 303, 'Applied', 'Round 1: Online assessment', NULL, 'faculty@example.com', '2026-12-11 10:00:00'),
 (30013, 303, 'Round 1: Online assessment', 'Rejected', 'Did not clear the online assessment', 'faculty@example.com', '2026-12-13 12:00:00'),
 (30014, 304, NULL, 'Applied', NULL, 'rahul.naidu@example.com', '2026-12-01 09:00:00'),
 (30015, 304, 'Applied', 'Round 1: Coding round', NULL, 'faculty@example.com', '2026-12-11 10:00:00'),
 (30016, 304, 'Round 1: Coding round', 'Round 2: Technical interview 1', NULL, 'faculty@example.com', '2026-12-13 10:00:00'),
 (30017, 304, 'Round 2: Technical interview 1', 'Round 3: Technical interview 2', NULL, 'faculty@example.com', '2026-12-15 18:00:00'),
 (30018, 304, 'Round 3: Technical interview 2', 'Round 4: Bar raiser', NULL, 'faculty@example.com', '2026-12-16 18:00:00'),
 (30019, 304, 'Round 4: Bar raiser', 'Selected (offer)', 'Cleared all rounds', 'faculty@example.com', '2026-12-18 17:30:00'),
 (30020, 304, 'Selected (offer)', 'Offer accepted', NULL, 'rahul.naidu@example.com', '2026-12-18 18:00:00'),
 (30021, 305, NULL, 'Applied', NULL, 'ananya.reddy@example.com', '2026-12-01 09:15:00'),
 (30022, 305, 'Applied', 'Round 1: Coding round', NULL, 'faculty@example.com', '2026-12-11 10:00:00'),
 (30023, 305, 'Round 1: Coding round', 'Round 2: Technical interview 1', NULL, 'faculty@example.com', '2026-12-13 10:00:00'),
 (30024, 305, 'Round 2: Technical interview 1', 'Round 3: Technical interview 2', NULL, 'faculty@example.com', '2026-12-15 18:00:00'),
 (30025, 305, 'Round 3: Technical interview 2', 'Round 4: Bar raiser', NULL, 'faculty@example.com', '2026-12-16 18:00:00'),
 (30026, 305, 'Round 4: Bar raiser', 'Rejected', 'Not selected in the final interview', 'faculty@example.com', '2026-12-17 19:00:00'),
 (30027, 306, NULL, 'Applied', NULL, 'divya.sri@example.com', '2026-12-21 10:00:00'),
 (30028, 306, 'Applied', 'Round 1: Online test', NULL, 'faculty@example.com', '2026-12-21 16:00:00'),
 (30029, 306, 'Round 1: Online test', 'Round 2: Technical interview', 'Cleared the online test', 'faculty@example.com', '2026-12-22 15:00:00'),
 (30030, 307, NULL, 'Applied', NULL, 'sneha.patel@example.com', '2026-12-22 11:00:00'),
 (30031, 308, NULL, 'Applied', NULL, 'vamsi.krishna@example.com', '2026-12-22 12:00:00');

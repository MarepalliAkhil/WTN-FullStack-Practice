-- University Placement Management System - start again with EMPTY databases
-- Run this ONCE if your databases were created by an older version of the project
-- (the new version adds selection rounds, resumes, offers and new status values, and MySQL keeps the old
-- column definitions). It deletes ALL placement data. Then start the services again: they create every
-- table automatically, and you can load 03-sample-data.sql.
DROP DATABASE IF EXISTS placement_student_db;
DROP DATABASE IF EXISTS placement_company_db;
DROP DATABASE IF EXISTS placement_application_db;
CREATE DATABASE placement_student_db;
CREATE DATABASE placement_company_db;
CREATE DATABASE placement_application_db;
SHOW DATABASES LIKE 'placement%';

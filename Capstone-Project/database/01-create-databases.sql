-- University Placement Management System
-- One database per microservice (run once in MySQL Workbench or the mysql command line).
-- The services also create their database automatically (createDatabaseIfNotExist=true).

CREATE DATABASE IF NOT EXISTS placement_student_db;      -- student-service
CREATE DATABASE IF NOT EXISTS placement_company_db;      -- company-service
CREATE DATABASE IF NOT EXISTS placement_application_db;  -- application-service

SHOW DATABASES LIKE 'placement%';

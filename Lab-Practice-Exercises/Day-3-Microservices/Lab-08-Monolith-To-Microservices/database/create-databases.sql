-- Day 08 - one database per microservice (Exercise 3)
-- The applications also create them automatically (createDatabaseIfNotExist=true).
CREATE DATABASE IF NOT EXISTS student_service_db;   -- used only by Student Service (8081)
CREATE DATABASE IF NOT EXISTS course_service_db;    -- used only by Course Service (8082)
CREATE DATABASE IF NOT EXISTS marks_service_db;     -- used only by Marks Service (8083)

-- Verify after starting the three services:
SHOW DATABASES LIKE '%service_db';
SELECT * FROM student_service_db.students;
SELECT * FROM course_service_db.courses;
SELECT * FROM marks_service_db.marks;

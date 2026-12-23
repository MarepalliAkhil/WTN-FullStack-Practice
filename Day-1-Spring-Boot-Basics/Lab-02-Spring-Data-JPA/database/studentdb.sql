-- Day 02 - Spring Data JPA and Database Connectivity
-- Run in MySQL Workbench or the MySQL command line.

-- Exercise 1, step 1: create the database
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

-- The students table is created by Hibernate (spring.jpa.hibernate.ddl-auto=update).
-- Its structure is the same as this:
-- CREATE TABLE students (
--     student_id   INT AUTO_INCREMENT PRIMARY KEY,
--     student_name VARCHAR(255) NOT NULL,
--     department   VARCHAR(255),
--     email        VARCHAR(255) UNIQUE,
--     marks        DOUBLE NOT NULL
-- );

-- Exercise 3: verify the records (run these after starting the application)
SHOW TABLES;
DESCRIBE students;
SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE student_name = 'Ravi Kumar';
SELECT * FROM students WHERE marks > 80;
SELECT COUNT(*) AS total_students FROM students;

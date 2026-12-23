-- Day 03 - Spring Data JPA Advanced Operations
-- Hibernate creates the tables. Run these queries after starting the application.

CREATE DATABASE IF NOT EXISTS studentdb_advanced;
USE studentdb_advanced;

SHOW TABLES;   -- addresses, courses, departments, student_course, students

-- One-to-One: student and address
SELECT s.student_name, a.city, a.state, a.pincode
FROM students s JOIN addresses a ON s.address_id = a.address_id;

-- One-to-Many: department and its students
SELECT d.name AS department, s.student_name
FROM departments d JOIN students s ON s.department_id = d.department_id
ORDER BY d.name;

-- Many-to-Many: students and courses (through the student_course table)
SELECT s.student_name, c.course_name
FROM students s
JOIN student_course sc ON sc.student_id = s.student_id
JOIN courses c ON c.course_id = sc.course_id
ORDER BY s.student_name;

-- Pagination in SQL: second page with 3 rows, sorted by name
SELECT student_id, student_name, marks FROM students
ORDER BY student_name LIMIT 3 OFFSET 3;

-- Same result as the JPQL department report
SELECT d.name, COUNT(*) AS total_students, AVG(s.marks) AS average_marks
FROM students s JOIN departments d ON s.department_id = d.department_id
GROUP BY d.name ORDER BY d.name;

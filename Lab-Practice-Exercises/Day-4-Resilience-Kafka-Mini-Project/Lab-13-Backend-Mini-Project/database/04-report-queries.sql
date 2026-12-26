-- Report queries (GenAI exercise 3). They join the three databases, which works only because all three
-- are on the same MySQL server: fine for reports and checking data, but the services themselves never do this.

-- Q1 All students of the CSE department, by name
SELECT student_id, student_name, email FROM student_service_db.students WHERE department = 'CSE' ORDER BY student_name;
-- Q2 Number of students in each department
SELECT department, COUNT(*) AS total_students FROM student_service_db.students GROUP BY department ORDER BY total_students DESC, department;
-- Q3 Average score per course (marks + course name across the two service databases)
SELECT c.course_name, COUNT(m.marks_id) AS entries, ROUND(AVG(m.score), 2) AS average_score
FROM marks_service_db.marks m JOIN course_service_db.courses c ON c.course_id = m.course_id
GROUP BY c.course_name ORDER BY average_score DESC;
-- Q4 Report card of student 1 (name, course, score)
SELECT s.student_name, c.course_name, m.score
FROM marks_service_db.marks m
JOIN student_service_db.students s ON s.student_id = m.student_id
JOIN course_service_db.courses c ON c.course_id = m.course_id
WHERE m.student_id = 1 ORDER BY c.course_name;
-- Q5 Students who have NO marks yet
SELECT s.student_id, s.student_name FROM student_service_db.students s
WHERE NOT EXISTS (SELECT 1 FROM marks_service_db.marks m WHERE m.student_id = s.student_id) ORDER BY s.student_id;
-- Q6 Highest score and who got it
SELECT s.student_name, c.course_name, m.score
FROM marks_service_db.marks m
JOIN student_service_db.students s ON s.student_id = m.student_id
JOIN course_service_db.courses c ON c.course_id = m.course_id
WHERE m.score = (SELECT MAX(score) FROM marks_service_db.marks);
-- Q7 Students registered through Kafka events (marks sheets)
SELECT student_id, student_name, department, received_at FROM marks_service_db.marks_sheets ORDER BY student_id;

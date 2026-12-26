-- The same sample rows the services insert on their first start (only needed for a manual setup)
INSERT INTO student_service_db.students (student_name, email, department) VALUES
    ('Ravi Kumar', 'ravi@example.com', 'CSE'),
    ('Priya Sharma', 'priya@example.com', 'ECE'),
    ('Kiran Rao', 'kiran@example.com', 'CSE');

INSERT INTO course_service_db.courses (course_name, credits, department) VALUES
    ('Java', 4, 'CSE'),
    ('DBMS', 3, 'CSE'),
    ('Networks', 3, 'ECE');

INSERT INTO marks_service_db.marks (student_id, course_id, score) VALUES
    (1, 1, 85.0),
    (1, 2, 78.0),
    (2, 3, 91.5);

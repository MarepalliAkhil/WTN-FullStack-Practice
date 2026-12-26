-- Tables as created by Hibernate in each service's own database (for reference / manual setup).
-- Note: marks.student_id and marks.course_id are NOT foreign keys - those rows live in other databases.

USE student_service_db;
CREATE TABLE IF NOT EXISTS students (
    student_id   INT          NOT NULL AUTO_INCREMENT,
    student_name VARCHAR(255) NOT NULL,
    email        VARCHAR(255) NOT NULL,
    department   VARCHAR(255) NOT NULL,
    PRIMARY KEY (student_id),
    UNIQUE KEY uk_students_email (email)
);

USE course_service_db;
CREATE TABLE IF NOT EXISTS courses (
    course_id   INT          NOT NULL AUTO_INCREMENT,
    course_name VARCHAR(255) NOT NULL,
    credits     INT          NOT NULL,
    department  VARCHAR(255) NOT NULL,
    PRIMARY KEY (course_id),
    UNIQUE KEY uk_courses_name (course_name)
);

USE marks_service_db;
CREATE TABLE IF NOT EXISTS marks (
    marks_id   INT    NOT NULL AUTO_INCREMENT,
    student_id INT    NOT NULL,   -- id from Student Service
    course_id  INT    NOT NULL,   -- id from Course Service
    score      DOUBLE NOT NULL,
    PRIMARY KEY (marks_id)
);

-- filled by the Kafka consumer when a student registers
CREATE TABLE IF NOT EXISTS marks_sheets (
    student_id    INT          NOT NULL,
    student_name  VARCHAR(255),
    department    VARCHAR(255),
    registered_at DATETIME(6),
    received_at   DATETIME(6),
    PRIMARY KEY (student_id)
);

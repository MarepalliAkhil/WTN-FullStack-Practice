-- Backend mini project: one database per microservice.
-- The services also create them automatically (createDatabaseIfNotExist=true + ddl-auto=update).
CREATE DATABASE IF NOT EXISTS student_service_db;
CREATE DATABASE IF NOT EXISTS course_service_db;
CREATE DATABASE IF NOT EXISTS marks_service_db;

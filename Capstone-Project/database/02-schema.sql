-- University Placement Management System - database schema
-- One database per microservice. The services also create these tables automatically
-- (spring.jpa.hibernate.ddl-auto=update); this script documents them and can create them by hand.
-- Generated from the tables the services created, then checked by running it on empty databases.

-- =================== placement_student_db ===================
CREATE DATABASE IF NOT EXISTS placement_student_db;
USE placement_student_db;

CREATE TABLE IF NOT EXISTS `notifications` (
  `notification_id` int(11) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `message` varchar(500) NOT NULL,
  `read_flag` bit(1) NOT NULL,
  `student_id` int(11) NOT NULL,
  `type` enum('APPLICATION_STATUS','DRIVE_PUBLISHED','PROFILE_VERIFICATION') NOT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `idx_notification_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `students` (
  `student_id` int(11) NOT NULL AUTO_INCREMENT,
  `backlogs` int(11) NOT NULL,
  `branch` enum('CIVIL','CSE','ECE','EEE','IT','MECH') NOT NULL,
  `cgpa` double NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(60) NOT NULL,
  `graduation_year` int(11) NOT NULL,
  `phone` varchar(10) DEFAULT NULL,
  `resume_link` varchar(300) DEFAULT NULL,
  `roll_number` varchar(15) NOT NULL,
  `skills` varchar(500) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `verification_remarks` varchar(300) DEFAULT NULL,
  `verification_status` enum('PENDING','REJECTED','VERIFIED') NOT NULL,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `UKe2rndfrsx22acpq2ty1caeuyw` (`email`),
  UNIQUE KEY `UKkmd86jf46110c60b412tjt2bg` (`roll_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `users` (
  `user_id` int(11) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `role` enum('ADMIN','FACULTY','STUDENT') NOT NULL,
  `student_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UKqh3otyipv2k9hqte4a1abcyhq` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =================== placement_company_db ===================
CREATE DATABASE IF NOT EXISTS placement_company_db;
USE placement_company_db;

CREATE TABLE IF NOT EXISTS `companies` (
  `company_id` int(11) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `industry` varchar(60) DEFAULT NULL,
  `location` varchar(60) DEFAULT NULL,
  `name` varchar(80) NOT NULL,
  `website` varchar(200) DEFAULT NULL,
  PRIMARY KEY (`company_id`),
  UNIQUE KEY `UK50ygfritln653mnfhxucoy8up` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drives` (
  `drive_id` int(11) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `drive_date` date DEFAULT NULL,
  `graduation_year` int(11) NOT NULL,
  `job_location` varchar(80) DEFAULT NULL,
  `job_role` varchar(80) NOT NULL,
  `job_type` enum('FULL_TIME','INTERNSHIP') NOT NULL,
  `last_date_to_apply` date NOT NULL,
  `max_backlogs` int(11) NOT NULL,
  `min_cgpa` double NOT NULL,
  `package_lpa` double NOT NULL,
  `status` enum('CLOSED','COMPLETED','DRAFT','OPEN') NOT NULL,
  `company_id` int(11) NOT NULL,
  PRIMARY KEY (`drive_id`),
  KEY `FKh9428gkqnlcna7aws0lns3xi9` (`company_id`),
  CONSTRAINT `FKh9428gkqnlcna7aws0lns3xi9` FOREIGN KEY (`company_id`) REFERENCES `companies` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drive_branches` (
  `drive_id` int(11) NOT NULL,
  `branch` enum('CIVIL','CSE','ECE','EEE','IT','MECH') NOT NULL,
  PRIMARY KEY (`drive_id`,`branch`),
  CONSTRAINT `FK5hs1r76hs11vp6tca4y9bdcd4` FOREIGN KEY (`drive_id`) REFERENCES `drives` (`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =================== placement_application_db ===================
CREATE DATABASE IF NOT EXISTS placement_application_db;
USE placement_application_db;

CREATE TABLE IF NOT EXISTS `applications` (
  `application_id` int(11) NOT NULL AUTO_INCREMENT,
  `applied_at` datetime(6) DEFAULT NULL,
  `branch` varchar(10) DEFAULT NULL,
  `company_name` varchar(80) DEFAULT NULL,
  `drive_id` int(11) NOT NULL,
  `job_role` varchar(80) DEFAULT NULL,
  `job_type` varchar(15) DEFAULT NULL,
  `package_lpa` double DEFAULT NULL,
  `remarks` varchar(300) DEFAULT NULL,
  `roll_number` varchar(15) DEFAULT NULL,
  `status` enum('APPLIED','REJECTED','SELECTED','SHORTLISTED','WITHDRAWN') NOT NULL,
  `student_id` int(11) NOT NULL,
  `student_name` varchar(60) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`application_id`),
  UNIQUE KEY `uk_student_drive` (`student_id`,`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `placement_records` (
  `record_id` int(11) NOT NULL AUTO_INCREMENT,
  `branch` varchar(10) DEFAULT NULL,
  `company_name` varchar(80) DEFAULT NULL,
  `graduation_year` int(11) DEFAULT NULL,
  `package_lpa` double DEFAULT NULL,
  `placed` bit(1) NOT NULL,
  `placed_at` datetime(6) DEFAULT NULL,
  `registered_at` datetime(6) DEFAULT NULL,
  `roll_number` varchar(15) DEFAULT NULL,
  `student_id` int(11) NOT NULL,
  `student_name` varchar(60) DEFAULT NULL,
  PRIMARY KEY (`record_id`),
  UNIQUE KEY `UK7lh7ayqkko3sfs4c82qtu8es0` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


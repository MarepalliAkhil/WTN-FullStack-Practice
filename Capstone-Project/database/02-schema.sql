-- University Placement Management System - database schema
-- One database per microservice. The services also create these tables automatically
-- (spring.jpa.hibernate.ddl-auto=update); this script documents them and can create them by hand.
-- Generated from the tables the services created, then checked by running it on empty databases.
-- If you have databases from an OLDER version of the project, run 00-reset-databases.sql first.


-- =================== placement_student_db (student-service) ===================
CREATE DATABASE IF NOT EXISTS placement_student_db;
USE placement_student_db;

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

CREATE TABLE IF NOT EXISTS `students` (
  `student_id` int(11) NOT NULL AUTO_INCREMENT,
  `backlogs` int(11) NOT NULL,
  `branch` enum('CIVIL','CSE','ECE','EEE','IT','MECH') NOT NULL,
  `cgpa` double NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(100) NOT NULL,
  `full_name` varchar(60) NOT NULL,
  `github_url` varchar(200) DEFAULT NULL,
  `graduation_year` int(11) NOT NULL,
  `linkedin_url` varchar(200) DEFAULT NULL,
  `phone` varchar(10) DEFAULT NULL,
  `resume_link` varchar(300) DEFAULT NULL,
  `roll_number` varchar(15) NOT NULL,
  `skills` varchar(500) DEFAULT NULL,
  `tenth_percent` double DEFAULT NULL,
  `twelfth_percent` double DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `verification_remarks` varchar(300) DEFAULT NULL,
  `verification_status` enum('PENDING','REJECTED','VERIFIED') NOT NULL,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `UKe2rndfrsx22acpq2ty1caeuyw` (`email`),
  UNIQUE KEY `UKkmd86jf46110c60b412tjt2bg` (`roll_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `resumes` (
  `resume_id` int(11) NOT NULL AUTO_INCREMENT,
  `data` mediumblob NOT NULL,
  `default_resume` bit(1) NOT NULL,
  `file_name` varchar(150) NOT NULL,
  `size_bytes` int(11) NOT NULL,
  `student_id` int(11) NOT NULL,
  `title` varchar(60) NOT NULL,
  `uploaded_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`resume_id`),
  KEY `idx_resume_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `notifications` (
  `notification_id` int(11) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `message` varchar(500) NOT NULL,
  `read_flag` bit(1) NOT NULL,
  `student_id` int(11) NOT NULL,
  `type` varchar(25) NOT NULL,
  PRIMARY KEY (`notification_id`),
  KEY `idx_notification_student` (`student_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `mail_campaigns` (
  `campaign_id` int(11) NOT NULL AUTO_INCREMENT,
  `also_notified` bit(1) NOT NULL,
  `audience` varchar(300) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `message` varchar(5000) NOT NULL,
  `recipients` int(11) NOT NULL,
  `sent_by` varchar(100) NOT NULL,
  `subject` varchar(150) NOT NULL,
  PRIMARY KEY (`campaign_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `mail_log` (
  `mail_id` int(11) NOT NULL AUTO_INCREMENT,
  `campaign_id` int(11) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `error` varchar(300) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `subject` varchar(200) NOT NULL,
  `to_address` varchar(150) NOT NULL,
  PRIMARY KEY (`mail_id`),
  KEY `idx_mail_log_campaign` (`campaign_id`),
  KEY `idx_mail_log_to` (`to_address`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =================== placement_company_db (company-service) ===================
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
  `allow_placed_students` bit(1) NOT NULL,
  `base_salary_lpa` double DEFAULT NULL,
  `bond_months` int(11) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(4000) DEFAULT NULL,
  `drive_date` date DEFAULT NULL,
  `graduation_year` int(11) NOT NULL,
  `job_location` varchar(80) DEFAULT NULL,
  `job_role` varchar(80) NOT NULL,
  `job_type` enum('FULL_TIME','INTERNSHIP','INTERNSHIP_PPO') NOT NULL,
  `joining_bonus` int(11) DEFAULT NULL,
  `joining_date` date DEFAULT NULL,
  `last_date_to_apply` date NOT NULL,
  `max_backlogs` int(11) NOT NULL,
  `min_cgpa` double NOT NULL,
  `min_tenth_percent` double DEFAULT NULL,
  `min_twelfth_percent` double DEFAULT NULL,
  `openings` int(11) DEFAULT NULL,
  `package_lpa` double NOT NULL,
  `required_skills` varchar(300) DEFAULT NULL,
  `resume_required` bit(1) NOT NULL,
  `status` enum('CLOSED','COMPLETED','DRAFT','OPEN') NOT NULL,
  `stipend_per_month` int(11) DEFAULT NULL,
  `work_mode` enum('HYBRID','ON_SITE','REMOTE') DEFAULT NULL,
  `company_id` int(11) NOT NULL,
  PRIMARY KEY (`drive_id`),
  KEY `FKh9428gkqnlcna7aws0lns3xi9` (`company_id`),
  CONSTRAINT `FKh9428gkqnlcna7aws0lns3xi9` FOREIGN KEY (`company_id`) REFERENCES `companies` (`company_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drive_benefits` (
  `drive_id` int(11) NOT NULL,
  `benefit` varchar(80) NOT NULL,
  PRIMARY KEY (`drive_id`,`benefit`),
  CONSTRAINT `FKm6q67k5n9h0d4rmfka9n7r0oe` FOREIGN KEY (`drive_id`) REFERENCES `drives` (`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drive_branches` (
  `drive_id` int(11) NOT NULL,
  `branch` enum('CIVIL','CSE','ECE','EEE','IT','MECH') NOT NULL,
  PRIMARY KEY (`drive_id`,`branch`),
  CONSTRAINT `FK5hs1r76hs11vp6tca4y9bdcd4` FOREIGN KEY (`drive_id`) REFERENCES `drives` (`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drive_questions` (
  `question_id` int(11) NOT NULL AUTO_INCREMENT,
  `options` varchar(500) DEFAULT NULL,
  `question_no` int(11) NOT NULL,
  `required` bit(1) NOT NULL,
  `text` varchar(300) NOT NULL,
  `type` enum('CHOICE','TEXT','YES_NO') NOT NULL,
  `drive_id` int(11) NOT NULL,
  PRIMARY KEY (`question_id`),
  KEY `FK1g5ydg5i8rnae3tw1wisgucfh` (`drive_id`),
  CONSTRAINT `FK1g5ydg5i8rnae3tw1wisgucfh` FOREIGN KEY (`drive_id`) REFERENCES `drives` (`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `drive_rounds` (
  `round_id` int(11) NOT NULL AUTO_INCREMENT,
  `mode` enum('OFFLINE','ONLINE') DEFAULT NULL,
  `name` varchar(80) NOT NULL,
  `round_date` date DEFAULT NULL,
  `round_no` int(11) NOT NULL,
  `venue` varchar(120) DEFAULT NULL,
  `drive_id` int(11) NOT NULL,
  PRIMARY KEY (`round_id`),
  KEY `FKriktb92qa36hpx30mks1h5d5i` (`drive_id`),
  CONSTRAINT `FKriktb92qa36hpx30mks1h5d5i` FOREIGN KEY (`drive_id`) REFERENCES `drives` (`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =================== placement_application_db (application-service) ===================
CREATE DATABASE IF NOT EXISTS placement_application_db;
USE placement_application_db;

CREATE TABLE IF NOT EXISTS `applications` (
  `application_id` int(11) NOT NULL AUTO_INCREMENT,
  `applied_at` datetime(6) DEFAULT NULL,
  `backlogs` int(11) DEFAULT NULL,
  `branch` varchar(10) DEFAULT NULL,
  `cgpa` double DEFAULT NULL,
  `company_name` varchar(80) DEFAULT NULL,
  `current_round` int(11) NOT NULL,
  `current_round_name` varchar(80) DEFAULT NULL,
  `drive_id` int(11) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `graduation_year` int(11) DEFAULT NULL,
  `job_role` varchar(80) DEFAULT NULL,
  `job_type` varchar(15) DEFAULT NULL,
  `offer_responded_at` datetime(6) DEFAULT NULL,
  `offer_status` enum('ACCEPTED','DECLINED','PENDING') DEFAULT NULL,
  `package_lpa` double DEFAULT NULL,
  `phone` varchar(10) DEFAULT NULL,
  `remarks` varchar(300) DEFAULT NULL,
  `resume_id` int(11) DEFAULT NULL,
  `resume_title` varchar(60) DEFAULT NULL,
  `roll_number` varchar(15) DEFAULT NULL,
  `skills` varchar(500) DEFAULT NULL,
  `status` enum('APPLIED','IN_PROCESS','REJECTED','SELECTED','WITHDRAWN') NOT NULL,
  `student_id` int(11) NOT NULL,
  `student_name` varchar(60) DEFAULT NULL,
  `tenth_percent` double DEFAULT NULL,
  `twelfth_percent` double DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`application_id`),
  UNIQUE KEY `uk_student_drive` (`student_id`,`drive_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `application_answers` (
  `answer_id` int(11) NOT NULL AUTO_INCREMENT,
  `answer` varchar(1000) DEFAULT NULL,
  `question_id` int(11) NOT NULL,
  `question_no` int(11) DEFAULT NULL,
  `question_text` varchar(300) NOT NULL,
  `application_id` int(11) NOT NULL,
  PRIMARY KEY (`answer_id`),
  KEY `FKp3xgkucys2gxlrtvr0uv7rl2g` (`application_id`),
  CONSTRAINT `FKp3xgkucys2gxlrtvr0uv7rl2g` FOREIGN KEY (`application_id`) REFERENCES `applications` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `application_history` (
  `history_id` int(11) NOT NULL AUTO_INCREMENT,
  `application_id` int(11) NOT NULL,
  `changed_at` datetime(6) NOT NULL,
  `changed_by` varchar(100) NOT NULL,
  `from_stage` varchar(100) DEFAULT NULL,
  `remarks` varchar(300) DEFAULT NULL,
  `to_stage` varchar(100) NOT NULL,
  PRIMARY KEY (`history_id`),
  KEY `idx_history_application` (`application_id`)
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

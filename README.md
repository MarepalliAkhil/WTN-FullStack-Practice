# WTN-FullStack-Practice

Wipro TalentNext full-stack hands-on lab exercises, built around one **Student Management System**.

The 40 lab exercises from the lab document are grouped into **7 days of work**. Each `Day-N` folder holds that day's labs, and each `Lab-NN` folder matches **Day NN** of the lab document.

| Day | Folder | Labs | Topic |
|---|---|---|---|
| 1 | [Day-1-Spring-Boot-Basics](Day-1-Spring-Boot-Basics) | 01-03 | Spring REST API, Spring Data JPA, advanced JPA |
| 2 | [Day-2-Validation-Testing-Docs](Day-2-Validation-Testing-Docs) | 04-06 | Exception handling and validation, JUnit/Mockito, Swagger/OpenAPI |
| 3 | [Day-3-Microservices](Day-3-Microservices) | 07-10 | Monolith to microservices, Eureka, OpenFeign, API Gateway |
| 4 | [Day-4-Resilience-Kafka-Mini-Project](Day-4-Resilience-Kafka-Mini-Project) | 11-13 | Resilience4J, Kafka, backend mini project, GenAI |
| 5 | [Day-5-React](Day-5-React) | 14-23 | React from setup to the React mini project |
| 6 | [Day-6-TypeScript-Angular](Day-6-TypeScript-Angular) | 24-33 | TypeScript, Angular, Angular Material |
| 7 | [Day-7-Capstone](Day-7-Capstone) | 34-40 | Full-stack capstone project |

`PROGRESS.md` shows which days are complete.

## What each folder contains

- **`Day-N/README.md`:** what was done that day, how to run it, and what was checked.
- **`Day-N/Lab-NN-Topic/`:** the source code, a `README.md` (aim, steps, how to run, output, viva questions), Postman collections and screenshots.

Some apps and code comments say "Day NN": that is the lab document's day number, the same as the Lab number.

## Stack

| Part | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.4, Spring Data JPA, Spring Cloud (Eureka, Gateway, OpenFeign, Resilience4J), Maven |
| Messaging | Apache Kafka |
| Database | MySQL 8 |
| Frontend | React 19 (Vite), Angular, TypeScript |
| Testing | JUnit 5, Mockito, MockMvc, Postman |

## Passwords and keys

**No password or key is stored in this repository.** The projects read them from:

- environment variables `DB_USERNAME` and `DB_PASSWORD` (in Eclipse: Run Configurations → Environment), or
- from Lab 09 on, the file `C:\Users\<you>\wipro-local.properties`, which is outside the repository:

  ```properties
  DB_USERNAME=root
  DB_PASSWORD=your_mysql_password
  ```

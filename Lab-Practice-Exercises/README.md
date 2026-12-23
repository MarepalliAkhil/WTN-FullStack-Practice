# Lab Practice Exercises

All hands-on lab exercises of the Wipro TalentNext Java Full Stack lab document, built around one **Student Management System**.

- **Day folders:** the exercises are grouped into **day folders**, one per day of work.
- **Lab folders:** each `Lab-NN` folder matches **Day NN of the lab document** and has its own `README.md` (aim, steps, how to run, output, viva questions), the source code, a Postman collection where needed, and screenshots.
- **Labs 34–40** (the capstone exercises) are done in the individual capstone project: [../Capstone-Project](../Capstone-Project).

| Day | Folder | Labs | Topics | Status |
|---|---|---|---|---|
| 1 | [Day-1-Spring-Boot-Basics](Day-1-Spring-Boot-Basics) | 01-03 | Spring REST API, Spring Data JPA, advanced JPA | done |
| 2 | [Day-2-Validation-Testing-Docs](Day-2-Validation-Testing-Docs) | 04-06 | Exception handling and validation, JUnit/Mockito, Swagger/OpenAPI | pending |
| 3 | [Day-3-Microservices](Day-3-Microservices) | 07-10 | Monolith to microservices, Eureka, OpenFeign, API Gateway | pending |
| 4 | [Day-4-Resilience-Kafka-Mini-Project](Day-4-Resilience-Kafka-Mini-Project) | 11-13 | Resilience4J, Kafka, backend mini project, GenAI | pending |
| 5 | [Day-5-React](Day-5-React) | 14-23 | React from setup to the React mini project | pending |
| 6 | [Day-6-TypeScript-Angular](Day-6-TypeScript-Angular) | 24-33 | TypeScript, Angular, Angular Material | pending |

Some apps and code comments say "Day NN": that is the lab document's day number, the same as the Lab number.

## Passwords

No password is stored in the code. The Spring Boot labs read the database login from:

- environment variables `DB_USERNAME` and `DB_PASSWORD` (in Eclipse: Run Configurations → Environment), or
- from Lab 09 on, the file `C:\Users\<you>\wipro-local.properties`, outside the repository.

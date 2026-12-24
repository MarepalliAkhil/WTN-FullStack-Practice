# Lab Practice Exercises

All hands-on lab exercises of the Wipro TalentNext Java Full Stack lab document, built around one **Student Management System**.

- **Day folders:** the exercises are grouped into **day folders**, one per day of work.
- **Lab folders:** each `Lab-NN` folder matches **Day NN of the lab document** and has its own `README.md` (aim, steps, how to run, output, viva questions), the source code, a Postman collection where needed, and screenshots.
- **Labs 34–40** (the capstone exercises) are done in the individual capstone project: [../Capstone-Project](../Capstone-Project).

| Day | Folder | Labs | Topics |
|---|---|---|---|
| 1 | [Day-1-Spring-Boot-Basics](Day-1-Spring-Boot-Basics) | 01-03 | Spring REST API, Spring Data JPA, advanced JPA |
| 2 | [Day-2-Validation-Testing-Docs](Day-2-Validation-Testing-Docs) | 04-06 | Exception handling and validation, JUnit/Mockito, Swagger/OpenAPI |
| 3 | [Day-3-Microservices](Day-3-Microservices) | 07-10 | Monolith to microservices, Eureka, OpenFeign, API Gateway |
| 4 | [Day-4-Resilience-Kafka-Mini-Project](Day-4-Resilience-Kafka-Mini-Project) | 11-13 | Resilience4J, Kafka, backend mini project, GenAI |
| 5 | [Day-5-React](Day-5-React) | 14-23 | React from setup to the React mini project |
| 6 | [Day-6-TypeScript-Angular](Day-6-TypeScript-Angular) | 24-33 | TypeScript, Angular, Angular Material |

## Run the whole lab project

Two scripts in this folder work for every lab. Double-click them, or run them in a Command Prompt.

| Script | What it does |
|---|---|
| `verify-all-labs.bat` | Builds and tests **every** lab in one go: all 34 Spring Boot projects with `mvnw.cmd package` (this also runs the JUnit tests) and all 21 React / Angular / TypeScript / Node.js projects with `npm install` + `npm run build`. Writes PASS / FAIL for each project to `verify-results.txt`. Needs no database, Eureka or Kafka. |
| `run-lab.bat` | Menu that **starts any lab with one choice**: every part opens in its own window and the browser opens at the right page. Examples: `run-lab.bat 13` starts Eureka, the three services and the gateway (plus Kafka); `run-lab.bat 23` starts the Lab 02 backend and the React app. Choose `S` to stop every lab window. |

**Why one lab at a time:** most labs use the same ports (8080, 8081-8083, 5173, 4200), and all labs together would be about 40 Java and Node programs. So `run-lab.bat` closes the previous lab before it starts the next one.

**Before the first run:**
- Java 17+, MySQL running, Node.js LTS (Angular needs 22.22.3+ or 24.15+), and Docker Desktop for Labs 12-13.
- The file `C:\Users\<you>\wipro-local.properties` with `DB_USERNAME=...` and `DB_PASSWORD=...`. `run-lab.bat` reads it for Labs 02-08; Labs 09-13 read it themselves.
- Every Spring Boot project has the Maven Wrapper (`mvnw.cmd`), so Maven does not need to be installed. It needs `java` on the PATH (or `JAVA_HOME`) and downloads Maven 3.9.9 once into `C:\Users\<you>\.m2`.
- The first run downloads the dependencies (a few minutes per lab; 20-40 minutes for `verify-all-labs.bat`).

Some apps and code comments say "Day NN": that is the lab document's day number, the same as the Lab number.

## Passwords

No password is stored in the code. The Spring Boot labs read the database login from:

- environment variables `DB_USERNAME` and `DB_PASSWORD` (in Eclipse: Run Configurations → Environment), or
- from Lab 09 on, the file `C:\Users\<you>\wipro-local.properties`, outside the repository.

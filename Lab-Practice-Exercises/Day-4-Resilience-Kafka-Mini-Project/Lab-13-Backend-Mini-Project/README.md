# Lab 13 - GenAI and Backend Evaluation + Backend Mini Project

## Aim

To use GenAI for API test cases, exception debugging, SQL queries and code review, and to complete the backend mini project: a Student Management Microservices application with Student, Course and Marks Services, Eureka, an API Gateway, Resilience4J, Kafka, MySQL, Swagger documentation and JUnit/Mockito tests.

## Architecture

![Architecture](documentation/architecture.png)

| Component | Port | Role |
|---|---|---|
| eureka-server | 8761 | Service registry (dashboard at http://localhost:8761) |
| api-gateway | 8080 | Single entry point: /api/students/**, /api/courses/**, /api/marks/**; 503 when a service is down |
| student-service | 8081 | Student CRUD and validation; Kafka **producer**; Resilience4J circuit breaker on its Feign call to Course Service |
| course-service | 8082 | Course CRUD and validation |
| marks-service | 8083 | Marks CRUD; report card using **OpenFeign + LoadBalancer**; Kafka **consumer** (marks sheets) |
| Kafka | 9092 | Topic `student-events` (3 partitions), `docker-compose.yml` |
| MySQL | 3306 | `student_service_db`, `course_service_db`, `marks_service_db` |

Each service has **Swagger UI** at `http://localhost:<port>/swagger-ui.html`.

## Folder structure

```
Lab-13-Backend-Mini-Project/
├── eureka-server/  api-gateway/  student-service/  course-service/  marks-service/
├── docker-compose.yml                Kafka
├── database/                         01-create-databases, 02-schema, 03-sample-data, 04-report-queries
├── documentation/architecture.png    (+ .dot source)
├── postman/Backend-Mini-Project.postman_collection.json
├── genai/                            the four GenAI exercises
└── screenshots/
```

## GenAI exercises (`genai/`)

| Exercise | File | Summary |
|---|---|---|
| 1. Generate API test cases | `01-generated-api-test-cases.md` | 22 test cases, all run in Postman: 30 checks passed |
| 2. Explain an exception and debug | `02-exception-explanation-and-debugging.md` | Two real errors from this project: "Port 8080 was already in use" and Kafka "Send failed" → 500 (fixed) |
| 3. Generate SQL and verify | `03-sql-queries-verified.md` | 7 queries run on the real databases and checked against hand-worked answers; a wrong GROUP BY caught (ERROR 1055) |
| 4. AI code review | `04-code-review.md` | Review of MarksService: N+1 remote calls, no cascade on student delete (confirmed with data), missing unique constraint, and more |

## Exercise 5: Backend mini project, how each requirement is met

| Requirement | Where |
|---|---|
| Student Registration Service | `student-service` (validation, 409 for a duplicate email, Kafka event on registration) |
| Course Management Service | `course-service` |
| Marks Management Service | `marks-service` (checks the student and course via Feign; report card) |
| Eureka Server | `eureka-server` |
| API Gateway | `api-gateway` |
| Resilience4J | `student-service`: `CourseLookupService` with `@CircuitBreaker` and fallback |
| Kafka integration | Producer in Student Service → `student-events` → consumer in Marks Service |
| MySQL database | One database per service; scripts in `database/` |
| Swagger API documentation | springdoc in all three services |
| JUnit and Mockito testing | 20 tests: Student Service 13, Course Service 3, Marks Service 4 |

## How to run

1. **Database password (once):** create `C:\Users\akhim\wipro-local.properties`, outside the repository:
   ```properties
   DB_USERNAME=root
   DB_PASSWORD=your_mysql_password
   ```
   Every service reads it automatically. Environment variables also work.
2. **Kafka:** start Docker Desktop, then in this folder run `docker compose up -d`.
3. **MySQL** running.
4. **Start in order** in Spring Tool Suite (Boot Dashboard, or Run As → Spring Boot App): `eureka-server` → `student-service`, `course-service`, `marks-service` → `api-gateway`. Wait about 30 seconds until all are UP at http://localhost:8761.
   - Without Spring Tool Suite, run `mvnw.cmd spring-boot:run` in each folder, one Command Prompt per service. The Maven Wrapper downloads Maven by itself.
5. Run `postman/Backend-Mini-Project.postman_collection.json` (Collection Runner).
6. Tests: `mvnw.cmd test` in a service folder, or right-click `src/test/java` → Run As → JUnit Test. The tests need no database, Eureka or Kafka.

## Output

**Postman/Newman against the full system** (Eureka, gateway, 3 services, Kafka, MySQL): **22 requests, 30 tests, 0 failed**. It covers:

- Eureka registration
- Student CRUD with 409 and 400 errors
- The circuit-breaker call and its state
- Course CRUD with validation
- Marks via Feign (with 400 for an unknown student)
- The report card
- The Kafka marks sheet for the new student
- The Swagger documents of all three services
- Clean-up deletes

**`mvn test`:**

```
student-service  Tests run: 13, Failures: 0, Errors: 0   BUILD SUCCESS
course-service   Tests run: 3,  Failures: 0, Errors: 0   BUILD SUCCESS
marks-service    Tests run: 4,  Failures: 0, Errors: 0   BUILD SUCCESS
```

**Database scripts:** `01` to `03` were run on empty databases, and `04` gives the expected report results.

Screenshots: `01-eureka-all-services.png`, `02-swagger-student-service.png`, `03-swagger-marks-service.png`, `04-report-card-via-gateway.png`.

The detailed behaviour of each part (load balancing, all circuit-breaker states, Kafka down) is shown in the Lab 09–12 READMEs. Kafka was tested here with a real Kafka 3.9 broker started from Spring's Kafka test library, because Docker images cannot be downloaded in my workspace.

## Viva questions

1. **How does a new student registration flow through the system?** Client → gateway (/api/students) → Student Service saves to its DB → publishes StudentRegisteredEvent → Kafka → Marks Service consumer opens a marks sheet.
2. **What happens if Course Service is down?** Student Service's circuit breaker returns the fallback (empty course list with a message); Marks Service returns 503 for calls that need courses; the gateway returns 503 for /api/courses; everything else keeps working.
3. **Why is GenAI output always verified?** It can be confidently wrong, for example invalid SQL or wrong status codes. Every query and test here was run against the real system before being accepted.

## Result

The GenAI exercises were completed and verified, and the backend mini project was built with three microservices, Eureka, an API Gateway, Resilience4J, Kafka, MySQL, Swagger and JUnit/Mockito tests, and tested end to end.

# GenAI Exercise 1 - Generate REST API test cases

**Tool:** Claude (Anthropic)

**Prompt**

> Generate test cases for the REST APIs of my Student Management microservices (Student, Course and Marks Services behind an API gateway on port 8080). Include positive and negative cases, the input and the expected HTTP status and result.

**Generated test cases** (reviewed and turned into `postman/Backend-Mini-Project.postman_collection.json`)

| ID | API | Input | Expected | Actual |
|---|---|---|---|---|
| TC01 | GET {eureka}/eureka/apps | – | 200, 4 services registered | Pass |
| TC02 | GET /api/students | – | 200, list | Pass |
| TC03 | GET /api/students/1 | id 1 | 200, "Ravi Kumar" | Pass |
| TC04 | POST /api/students | valid new student | 201, id returned, Kafka event sent | Pass |
| TC05 | POST /api/students | email already used | 409 Conflict | Pass |
| TC06 | POST /api/students | empty name, bad email, empty department | 400 with field errors | Pass |
| TC07 | PUT /api/students/{id} | new department | 200 | Pass |
| TC08 | GET /api/students/1/courses | Course Service up | 200, `fromFallback=false` | Pass |
| TC09 | GET {student}/students/circuit-breaker | – | 200, state CLOSED | Pass |
| TC10 | GET /api/courses | – | 200 | Pass |
| TC11 | POST /api/courses | valid course | 201 | Pass |
| TC12 | POST /api/courses | credits 9 | 400 "Credits must be 1 to 6" | Pass |
| TC13 | POST /api/marks | new student + new course, score 88 | 201 (Feign checks both exist) | Pass |
| TC14 | POST /api/marks | studentId 999 | 400 "Student 999 does not exist ..." | Pass |
| TC15 | GET /api/marks/report/{id} | new student | 200, 1 course, average 88, Pass | Pass |
| TC16 | GET /api/marks/sheets | after TC04 | 200, contains the new student (Kafka consumer) | Pass |
| TC17–19 | GET /v3/api-docs on 8081, 8082, 8083 | – | 200, documents the paths | Pass |
| TC20–22 | DELETE marks, course, student | ids from above | 204 | Pass |

**Run result (Newman):** 22 requests, 30 assertions, 0 failed.

**How the AI output was checked:** every generated case was run against the running system (gateway, Eureka, the three services, Kafka and MySQL), and the "Actual" column is the real result. Expected values such as the status codes (400 for validation, 409 for a duplicate email, 503 for a service that is down) were checked against what the code really returns, not just accepted from the AI's wording.

AI-generated tests must be checked against the real API before trusting them.

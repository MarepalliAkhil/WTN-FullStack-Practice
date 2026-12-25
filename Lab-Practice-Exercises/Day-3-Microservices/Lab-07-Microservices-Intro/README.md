# Lab 07 - Introduction to Microservices

## Aim

To develop a monolithic Student Management application with Student, Course, Marks and Department modules, identify the dependencies between the modules, draw the monolithic architecture, and explain how monolithic and microservices architectures differ.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Data JPA, Validation, MySQL, Postman, Graphviz (diagrams)

## Exercise 1: The monolith (`student-monolith/`)

One Spring Boot project, one jar, one process (port 8080) and **one database** (`monolithdb`). Each module is a Java package with its own entity, repository, service and controller:

| Module | Package | Endpoints |
|---|---|---|
| Department | `com.wipro.monolith.department` | GET/POST /departments, GET /departments/{id} |
| Student | `com.wipro.monolith.student` | GET/POST /students, GET /students/{id}, GET /students/department/{id} |
| Course | `com.wipro.monolith.course` | GET/POST /courses, GET /courses/{id} |
| Marks | `com.wipro.monolith.marks` | GET/POST /marks, GET /marks/report/{studentId} |
| Shared | `com.wipro.monolith.common` | GlobalExceptionHandler, SampleDataLoader |

`GET /marks/report/{studentId}` builds a report card using **all four modules** in one Java call chain:

```json
{"studentId":1,"studentName":"Ravi Kumar","department":"Computer Science and Engineering",
 "courses":[{"courseName":"Java","credits":4,"score":85.0},{"courseName":"DBMS","credits":3,"score":78.0}],
 "average":81.5,"result":"Pass"}
```

## Exercise 2: Dependencies between modules

![Module dependencies](docs/module-dependencies.png)

| Module | Depends on | How |
|---|---|---|
| Department | nothing | |
| Student | Department | `StudentService` calls `DepartmentService.getById()`; foreign key `students.department_id` |
| Course | Department | `CourseService` calls `DepartmentService.getById()`; foreign key `courses.department_id` |
| Marks | Student, Course | `MarksService` calls `StudentService.getById()` and `CourseService.getById()`; foreign keys `marks.student_id`, `marks.course_id` |

So Department is the base, and Marks depends on the most. When splitting into microservices, these direct Java calls and foreign keys must become **REST calls** between services.

## Exercise 3: Monolithic architecture

![Monolithic architecture](docs/monolith-architecture.png)

The diagram sources (`docs/*.dot`) can be redrawn with Graphviz: `dot -Tpng monolith-architecture.dot -o monolith-architecture.png`.

## Exercise 4: Monolith vs microservices

![Microservices architecture](docs/microservices-architecture.png)

| | Monolithic | Microservices |
|---|---|---|
| Deployment | One jar for everything | One jar per service (student, course, marks) |
| Database | One shared database | One database per service |
| Module communication | Direct Java method calls (fast, simple) | REST/HTTP or messages (Kafka) over the network |
| Scaling | Scale the whole app, even if only Marks is busy | Scale only the busy service |
| A failure | One bug or crash can stop everything | Other services keep running (verified on Lab 08) |
| Change and release | Rebuild and redeploy the whole app | Release one service on its own |
| Technology | One stack for all | Each service can choose its own |
| Complexity | Simple to develop, test and debug | Needs discovery (Eureka), a gateway, circuit breakers, distributed tracing |
| Data consistency | Easy: one transaction, foreign keys | Harder: no cross-service foreign keys; eventual consistency |
| Good for | Small teams and apps, starting a project | Large systems, many teams, parts with different load |

## How to run

1. Start MySQL.
2. Import `student-monolith` into Eclipse as an Existing Maven Project.
3. Run `StudentMonolithApplication.java` with `DB_USERNAME` and `DB_PASSWORD` (Run Configurations > Environment).
4. Import `postman/Student-Monolith.postman_collection.json` and run requests 1 to 12.

## Output

Postman/Newman run against the application and MySQL: **12 requests, 20 tests, 0 failed**, including adding a student to a missing department (404), marks for a missing student (404), an invalid score (400), and two report cards.

MySQL `monolithdb` contains all four tables: `courses`, `departments`, `marks`, `students`.

Built with `mvn package` and run as a jar.

## Viva questions

1. **Why is a monolith often the right first step?** It is simpler to build, test and deploy; you can split it later, once the module boundaries are clear.
2. **Which module is hardest to move into its own service here, and why?** Marks: it depends on both Student and Course, so it needs REST calls to two services and cannot use foreign keys to them.
3. **What is lost when each service has its own database?** Foreign keys and single transactions across tables; each service must check the other's data through its API.

## Result

A monolithic Student Management application with four modules was built and tested, its module dependencies were identified, and its architecture was drawn and compared with microservices.

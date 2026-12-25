# Lab 08 - Convert Monolith into Microservices

## Aim

To split the Student Management application into three independent Spring Boot applications (Student Service on 8081, Course Service on 8082 and Marks Service on 8083), each with its own REST controller, service class and database, and test each service independently with Postman.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Data JPA, Validation, MySQL, Postman

## Exercise 1: Independent projects

```
Lab-08-Monolith-To-Microservices/
├── student-service/   port 8081   database student_service_db
├── course-service/    port 8082   database course_service_db
├── marks-service/     port 8083   database marks_service_db
├── database/create-databases.sql
└── postman/Student-Microservices.postman_collection.json
```

Each folder is a complete Maven project with its own `pom.xml`, main class and `application.properties`. Each can be built, started and stopped on its own.

## Exercise 2: Separate controllers and service classes

| Service | Controller | Endpoints |
|---|---|---|
| Student Service | `StudentController` | GET/POST /students, GET/PUT/DELETE /students/{id}, GET /students/department/{department} |
| Course Service | `CourseController` | GET/POST /courses, GET/PUT/DELETE /courses/{id}, GET /courses/department/{department} |
| Marks Service | `MarksController` | GET/POST /marks, GET/PUT/DELETE /marks/{id}, GET /marks/student/{studentId} |

Each also has its own entity, repository, service, `GlobalExceptionHandler` (404 and validation 400) and sample data.

## Exercise 3: Separate databases

| Service | Database | Table |
|---|---|---|
| Student Service | `student_service_db` | students |
| Course Service | `course_service_db` | courses |
| Marks Service | `marks_service_db` | marks |

Script: `database/create-databases.sql`. The apps also create the databases themselves.

**Important design change from the monolith:** in Marks Service, `studentId` and `courseId` are **plain numbers, not foreign keys**, because students and courses live in other services' databases. Checking that a student exists before saving marks needs a REST call to Student Service; that is added on Lab 09 with OpenFeign.

## How to run

1. Start MySQL.
2. Import all three folders into Eclipse as Existing Maven Projects.
3. Run each main class with `DB_USERNAME` and `DB_PASSWORD` (Run Configurations > Environment):
   - `StudentServiceApplication` → http://localhost:8081/students
   - `CourseServiceApplication` → http://localhost:8082/courses
   - `MarksServiceApplication` → http://localhost:8083/marks
4. Import the Postman collection. It has one folder per service, and each folder can be run alone.

## Exercise 4: Output

Postman/Newman run with all three services and MySQL: **21 requests, 28 tests, 0 failed**:
- Student Service: list, get, by department, add, update, invalid data (400), not found (404), delete.
- Course Service: list, by department, add, credits 9 → "Credits must be 1 to 6", not found, delete.
- Marks Service: list, marks of student 1, add, score 120 → 400, update, delete, not found.

**Independence test:** with Course Service stopped:

```
course :8082 -> no response (stopped)
student:8081 -> 200
marks  :8083 -> 200
```

The other services kept working. In the Lab 07 monolith, one stopped application means everything is down.

All three services were built with `mvn package` and run as jars.

## Viva questions

1. **Why does each microservice have its own database?** So services are independent: one service's schema changes or downtime cannot break another; they share data only through APIs.
2. **How would Marks Service show a student's name?** It calls Student Service's REST API (GET /students/{id}), done with OpenFeign on Lab 09.
3. **Why must the ports be different?** All three run on the same machine; two applications cannot listen on the same port.

## Result

The monolith was converted into three independent Spring Boot microservices with separate controllers, services and databases, and each was tested on its own.

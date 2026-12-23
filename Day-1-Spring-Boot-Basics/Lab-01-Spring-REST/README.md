# Lab 01 - Spring REST API Fundamentals

## Aim

To create a Student Management REST API using Spring Boot and perform CRUD operations (Create, Read, Update, Delete) with HTTP methods.

## Tools used

Java 17 (JDK 17 or newer), Spring Boot 3.4.4, Maven, Postman

## Project structure

```
Lab-01-Spring-REST/
├── pom.xml
├── postman/Student-API.postman_collection.json
├── screenshots/
└── src/main/java/com/wipro/student/
    ├── StudentManagementApplication.java   starts the application
    ├── model/Student.java                  student data
    ├── service/StudentService.java         add, find, update, delete logic
    └── controller/StudentController.java   REST endpoints
```

## Steps

1. Created a Spring Boot project with the Spring Web dependency.
2. Created the `Student` class with studentId, studentName, department, email and marks.
3. Created `StudentService`, which stores students in a Map (in memory).
4. Created `StudentController` with five endpoints.
5. Tested all endpoints using Postman.

## Endpoints

| Method | URL | Work | Success | If not found |
|---|---|---|---|---|
| GET | /students | Get all students | 200 | - |
| GET | /students/{id} | Get one student | 200 | 404 |
| POST | /students | Add a student | 201 | - |
| PUT | /students/{id} | Update a student | 200 | 404 |
| DELETE | /students/{id} | Delete a student | 204 | 404 |

## How to run

**In Eclipse**

1. File > Import > Maven > Existing Maven Projects, then select this folder.
2. Right-click `StudentManagementApplication.java` > Run As > Java Application.
3. Open http://localhost:8080/students

**In a terminal** (only if Maven is installed)

```
mvn spring-boot:run
```

**Test in Postman**

1. Import `postman/Student-API.postman_collection.json`.
2. Send the six requests in order, from 1 to 6.

## Output

GET /students - `200 OK`

```json
[
  {"studentId":1,"studentName":"Ravi Kumar","department":"CSE","email":"ravi@example.com","marks":85.0},
  {"studentId":2,"studentName":"Priya Sharma","department":"ECE","email":"priya@example.com","marks":91.5}
]
```

POST /students - `201 Created`

```json
{"studentId":3,"studentName":"Anil Reddy","department":"CSE","email":"anil@example.com","marks":78.0}
```

PUT /students/3 - `200 OK`

```json
{"studentId":3,"studentName":"Anil Reddy","department":"CSE","email":"anil@example.com","marks":88.0}
```

DELETE /students/3 - `204 No Content`

GET /students/3 after deleting - `404 Not Found`

## Note

Data is stored in memory, so new students are lost when the application stops. MySQL is added on Lab 02.

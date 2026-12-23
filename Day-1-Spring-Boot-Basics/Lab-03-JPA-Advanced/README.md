# Lab 03 - Spring Data JPA Advanced Operations

## Aim

To add pagination and sorting, entity relationships (One-to-One, One-to-Many, Many-to-Many) and custom JPQL queries to the Student Management application.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Data JPA (Hibernate), MySQL, Maven, Postman

## Project structure

```
Lab-03-JPA-Advanced/
├── pom.xml
├── database/studentdb_advanced.sql
├── postman/Student-JPA-Advanced.postman_collection.json
└── src/main/java/com/wipro/student/
    ├── entity/       Student, Address, Department, Course
    ├── dto/          StudentRequest, DepartmentReport
    ├── repository/   StudentRepository (JPQL), DepartmentRepository, CourseRepository
    ├── service/      StudentService
    ├── controller/   StudentController, DepartmentCourseController
    └── config/       SampleDataLoader (3 departments, 4 courses, 8 students)
```

## Database design

```
departments 1 ──── * students 1 ──── 1 addresses
                        *
                        │  student_course (join table)
                        *
                     courses
```

## Steps

**Exercise 1: Pagination and sorting**

| Requirement | Endpoint |
|---|---|
| Students page by page | GET /students?page=0&size=3 |
| Sort by name | GET /students/sorted/name, or `?sortBy=studentName` |
| Sort by marks | GET /students/sorted/marks (highest first), or `?sortBy=marks&direction=desc` |
| Students of one department | GET /students/department/CSE?page=0&size=2 |

Uses `PageRequest.of(page, size, sort)` and `Sort.by(...)`. Page numbers start at 0.

**Exercise 2: Entity relationships**

| Relationship | Code | Table |
|---|---|---|
| Student and Address, One-to-One | `@OneToOne(cascade = ALL)` in Student | `students.address_id` |
| Department and Students, One-to-Many | `@OneToMany(mappedBy = "department")` in Department, `@ManyToOne` in Student | `students.department_id` |
| Students and Courses, Many-to-Many | `@ManyToMany` + `@JoinTable` in Student | `student_course` |

**Exercise 3: Custom JPQL queries** (in `StudentRepository`)

| Query | Endpoint |
|---|---|
| Marks between two values | GET /students/marks-between?min=70&max=90 |
| Students of a course (JOIN) | GET /students/course/Java |
| Students of a city | GET /students/city/Vijayawada |
| Count and average marks per department (GROUP BY) | GET /students/report/departments |
| Topper (subquery) | GET /students/topper |

## How to run

1. Start MySQL.
2. Import the project in Eclipse as an Existing Maven Project.
3. Run `StudentJpaAdvancedApplication.java` with the environment variables `DB_USERNAME` and `DB_PASSWORD` (Run Configurations > Environment), the same as Lab 02.
4. The database `studentdb_advanced` and its 5 tables are created automatically, with sample data.
5. Import the Postman collection and send requests 1 to 16 in order.
6. Run `database/studentdb_advanced.sql` in MySQL Workbench.

## Output

GET /students?page=0&size=3&sortBy=marks&direction=desc - `200 OK` (shortened)

```json
{
  "content": [
    {"studentId":7,"studentName":"Manoj Kumar","marks":95.0,
     "address":{"city":"Hyderabad","state":"Telangana","pincode":"500001"},
     "department":{"departmentId":1,"name":"CSE"},
     "courses":[{"courseName":"DBMS"},{"courseName":"Java"},{"courseName":"React"}]},
    {"studentId":2,"studentName":"Priya Sharma","marks":91.5, "...": "..."},
    {"studentId":5,"studentName":"Arjun Varma","marks":88.0, "...": "..."}
  ],
  "page": {"size":3,"number":0,"totalElements":8,"totalPages":3}
}
```

GET /students/report/departments - `200 OK`

```json
[
  {"department":"CSE","totalStudents":3,"averageMarks":84.0},
  {"department":"ECE","totalStudents":3,"averageMarks":79.16666666666667},
  {"department":"IT","totalStudents":2,"averageMarks":71.5}
]
```

Students, departments, cities and courses in MySQL:

```
+--------------+------------+------------+-----------------+
| student_name | department | city       | courses         |
+--------------+------------+------------+-----------------+
| Ravi Kumar   | CSE        | Vijayawada | DBMS,Java       |
| Priya Sharma | ECE        | Guntur     | Networks        |
| Kiran Rao    | CSE        | Vijayawada | Java,React      |
| Sneha Reddy  | IT         | Hyderabad  | DBMS,React      |
| Arjun Varma  | ECE        | Guntur     | Java,Networks   |
| Divya Teja   | IT         | Vizag      | React           |
| Manoj Kumar  | CSE        | Hyderabad  | DBMS,Java,React |
| Lakshmi Devi | ECE        | Vijayawada | DBMS            |
+--------------+------------+------------+-----------------+
```

Postman: 16 requests, 26 tests, 0 failed.

## Note

An unknown `sortBy` field (for example `?sortBy=abc`) gives a 500 error for now. Proper error messages are added on Lab 04.

## Result

Pagination, sorting, all three relationships and the JPQL queries work and were verified in MySQL.

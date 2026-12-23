# Lab 02 - Spring Data JPA and Database Connectivity

## Aim

To connect the Student Management application to a MySQL database using Spring Data JPA, and to store, read, update and delete students in the database.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Data JPA (Hibernate), MySQL, Maven, Postman

## Project structure

```
Lab-02-Spring-Data-JPA/
├── pom.xml
├── database/studentdb.sql                 create database + verify queries
├── postman/Student-JPA-API.postman_collection.json
└── src/main/java/com/wipro/student/
    ├── StudentJpaApplication.java
    ├── entity/Student.java                @Entity mapped to the students table
    ├── repository/StudentRepository.java  extends JpaRepository + custom methods
    ├── service/StudentService.java
    ├── controller/StudentController.java
    └── config/SampleDataLoader.java       inserts 5 students on first run
```

## Steps

**Exercise 1: Connect Spring Boot with MySQL**

1. Created the database `studentdb` (see `database/studentdb.sql`; the URL also has `createDatabaseIfNotExist=true`).
2. Configured `application.properties` with the MySQL URL. The username and password are read from the environment variables `DB_USERNAME` and `DB_PASSWORD`, so no password is in the code.
3. Created the `Student` entity using `@Entity`, `@Table`, `@Id` and `@GeneratedValue`.
4. Created `StudentRepository extends JpaRepository<Student, Integer>`.
5. Used `save()`, `findAll()`, `findById()` and `deleteById()` in `StudentService`.

**Exercise 2: Custom repository methods**

| Method | SQL that Spring generates | Endpoint |
|---|---|---|
| `findByDepartment(String)` | `WHERE department = ?` | GET /students/department/{department} |
| `findByStudentName(String)` | `WHERE student_name = ?` | GET /students/name/{name} |
| `findByMarksGreaterThan(double)` | `WHERE marks > ?` | GET /students/marks-greater-than/{marks} |

**Exercise 3: Verify the records in MySQL**

Ran the queries in `database/studentdb.sql` in MySQL Workbench.

## All endpoints

| Method | URL | Result |
|---|---|---|
| GET | /students | all students |
| GET | /students/{id} | one student, or 404 |
| POST | /students | adds a student, 201 |
| PUT | /students/{id} | updates a student, or 404 |
| DELETE | /students/{id} | deletes, 204, or 404 |
| GET | /students/department/CSE | students of CSE |
| GET | /students/name/Ravi Kumar | students with that name |
| GET | /students/marks-greater-than/80 | students above 80 |

## How to run

1. Start MySQL (MySQL Workbench or the MySQL80 service).
2. In Eclipse: File > Import > Maven > Existing Maven Projects, then select this folder.
3. Right-click `StudentJpaApplication.java` > Run As > Run Configurations > **Environment** tab > Add:
   - `DB_USERNAME` = your MySQL user (for example `root`)
   - `DB_PASSWORD` = your MySQL password
4. Click Run. The console shows `create table students ...` the first time.
5. Import the Postman collection and send requests 1 to 9 in order.
6. Run `database/studentdb.sql` in MySQL Workbench to see the rows.

Never write the password inside `application.properties`.

## Output

Table created by Hibernate:

```
create table students (student_id integer not null auto_increment, department varchar(255),
email varchar(255), marks float(53) not null, student_name varchar(255) not null,
primary key (student_id))
```

GET /students/department/CSE - `200 OK`

```json
[
  {"studentId":1,"studentName":"Ravi Kumar","department":"CSE","email":"ravi@example.com","marks":85.0},
  {"studentId":3,"studentName":"Kiran Rao","department":"CSE","email":"kiran@example.com","marks":72.0}
]
```

GET /students/marks-greater-than/80 - `200 OK`

```json
[
  {"studentId":1,"studentName":"Ravi Kumar","department":"CSE","email":"ravi@example.com","marks":85.0},
  {"studentId":2,"studentName":"Priya Sharma","department":"ECE","email":"priya@example.com","marks":91.5},
  {"studentId":5,"studentName":"Arjun Varma","department":"ECE","email":"arjun@example.com","marks":88.0}
]
```

`SELECT * FROM students;` in MySQL:

```
+------------+------------+-------------------+-------+--------------+
| student_id | department | email             | marks | student_name |
+------------+------------+-------------------+-------+--------------+
|          1 | CSE        | ravi@example.com  |    85 | Ravi Kumar   |
|          2 | ECE        | priya@example.com |  91.5 | Priya Sharma |
|          3 | CSE        | kiran@example.com |    72 | Kiran Rao    |
|          4 | IT         | sneha@example.com |    64 | Sneha Reddy  |
|          5 | ECE        | arjun@example.com |    88 | Arjun Varma  |
+------------+------------+-------------------+-------+--------------+
```

Postman: 9 requests, 14 tests, 0 failed.

## Result

Student records are stored in MySQL and all CRUD and custom query endpoints work. Unlike Lab 01, data is not lost when the application stops.

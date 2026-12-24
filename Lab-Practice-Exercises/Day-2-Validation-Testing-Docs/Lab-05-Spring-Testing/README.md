# Lab 05 - Spring Testing and Mocking

## Aim

To write JUnit test cases for StudentService (creation, retrieval, not found, deletion) using Mockito, and integration tests for the REST endpoints using MockMvc.

## Tools used

Java 17, Spring Boot 3.4.4, JUnit 5, Mockito, MockMvc (spring-boot-starter-test)

The application code is the Lab 04 project (exceptions and validation); this day adds the tests in `src/test/java`.

## Steps

**Exercises 1 to 3: `service/StudentServiceTest.java`** (JUnit 5 + Mockito, no Spring, no database)

| Mockito feature | Use |
|---|---|
| `@ExtendWith(MockitoExtension.class)` | Turns on Mockito for JUnit 5 |
| `@Mock StudentRepository` | A fake repository |
| `@InjectMocks StudentService` | The real service, with the fake repository put into it |
| `when(...).thenReturn(...)` | Decides what the fake returns, for example `findById(99)` → empty |
| `verify(...)` | Checks a method was called, or `never()` called |

| Exercise 2 area | Tests |
|---|---|
| 1. Student creation | saves a new student; duplicate email throws and never saves |
| 2. Student retrieval | getStudentById found; getAllStudents returns the list |
| 3. Student not found | getStudentById(99) throws with the message; updateStudent(99) saves nothing |
| 4. Student deletion | deleteById called once; unknown id throws and deleteById is never called |
| Extra | updateMarks(120) throws before touching the database; valid marks are saved |

**Exercise 4: `controller/StudentControllerTest.java`** (MockMvc)

`@WebMvcTest(StudentController.class)` starts only the web layer: the controller, `@ControllerAdvice`, JSON conversion and `@Valid`. The service is replaced by `@MockitoBean`. MockMvc sends HTTP requests without a real server or database and checks the status and JSON with `jsonPath`.

| Request | Expected |
|---|---|
| GET /students | 200, 2 students |
| GET /students/1 | 200, id and email |
| GET /students/99 | 404 with message and path |
| POST /students (valid) | 201 |
| POST /students (invalid) | 400 with 3 field errors; service never called |
| POST /students (duplicate) | 409 |
| PATCH /students/1/marks?value=120 | 400 InvalidMarksException message |
| GET /students/abc | 400 type-mismatch message |
| DELETE /students/1 | 204 |
| DELETE /students/99 | 404 |

## How to run

The tests do **not** need MySQL.

- **Eclipse:** right-click `src/test/java` > Run As > JUnit Test.
- **Terminal:** `mvn test`

To run the application itself, use the same steps as Lab 04.

## Output

```
[        20 tests found           ]
[        20 tests successful      ]
[         0 tests failed          ]
```

Every test name and result is in `test-results.txt`.

**Do the tests really catch bugs?** As a check, the marks rule in the service was changed on purpose (removing the `> 100` check). The test "updateMarks rejects 120..." then **failed**, so the tests detect real mistakes.

`mvn test` output:

```
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.wipro.student.service.StudentServiceTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0 -- in com.wipro.student.controller.StudentControllerTest
[INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Viva questions

1. **Why mock the repository in a service test?** To test only the service's logic: fast, no database, and each test controls exactly what the repository returns.
2. **@WebMvcTest vs @SpringBootTest?** @WebMvcTest loads only the web layer (controllers, advice, JSON); @SpringBootTest starts the whole application, including the database.
3. **What does `verify(repo, never()).save(any())` prove?** That a failing request, such as a duplicate email, never reaches the database.

## Result

20 JUnit tests using Mockito and MockMvc were written and all passed, covering creation, retrieval, not-found, deletion and every REST endpoint.

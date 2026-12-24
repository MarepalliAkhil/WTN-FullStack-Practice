# Lab 04 - Exception Handling and REST API Validation

## Aim

To create custom exceptions, handle all errors in one place with @ControllerAdvice and @ExceptionHandler, and validate request data with @Valid and validation annotations.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Data JPA, Spring Validation (Hibernate Validator), MySQL, Postman

## Steps

**Exercise 1: Custom exceptions** (`exception/`)

| Exception | Thrown when | HTTP status |
|---|---|---|
| `StudentNotFoundException` | No student has the given id | 404 Not Found |
| `DuplicateStudentException` | Another student already uses the email (checked ignoring upper/lower case) | 409 Conflict |
| `InvalidMarksException` | `PATCH /students/{id}/marks?value=` is outside 0–100 | 400 Bad Request |

**Exercise 2: Global exception handling** (`GlobalExceptionHandler.java`)

`@ControllerAdvice` makes one class handle exceptions for every controller; each `@ExceptionHandler` method handles one exception type. The controller has no try/catch. Every error returns the same JSON shape:

```json
{
  "timestamp": "2026-12-19T14:13:14.139",
  "status": 404,
  "error": "Not Found",
  "message": "Student not found with id 99",
  "path": "/students/99"
}
```

Also handled: invalid JSON, text where a number is expected (`/students/abc`), and any unexpected error (500 with a safe message, never a Java stack trace).

**Exercise 3: Validation** (`entity/Student.java` + `@Valid` in the controller)

| Rule | Annotation | Message |
|---|---|---|
| Name cannot be empty | `@NotBlank` | Student name cannot be empty |
| Email must be valid | `@NotBlank`, `@Email` | Email must be valid |
| Marks between 0 and 100 | `@NotNull`, `@DecimalMin("0")`, `@DecimalMax("100")` | Marks must be between 0 and 100 |
| Department required | `@NotBlank` | Department cannot be empty |

When `@Valid` fails, `MethodArgumentNotValidException` is handled and **all** field errors are returned together:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/students",
  "fieldErrors": {
    "marks": "Marks must be between 0 and 100",
    "studentName": "Student name cannot be empty",
    "email": "Email must be valid",
    "department": "Department cannot be empty"
  }
}
```

## Endpoints

| Method | URL | Success | Errors |
|---|---|---|---|
| GET | /students | 200 | |
| GET | /students/{id} | 200 | 404, 400 (non-number id) |
| POST | /students | 201 | 400 (validation), 409 (duplicate email) |
| PUT | /students/{id} | 200 | 400, 404, 409 |
| PATCH | /students/{id}/marks?value=95 | 200 | 400 (InvalidMarksException), 404 |
| DELETE | /students/{id} | 204 | 404 |

## How to run

1. Start MySQL.
2. Import into Eclipse as an Existing Maven Project.
3. Run `StudentValidationApplication.java` with the environment variables `DB_USERNAME` and `DB_PASSWORD` (Run Configurations > Environment).
4. Import `postman/Student-Validation-API.postman_collection.json` and run requests 1 to 16 in order (or use the Collection Runner).

## Output

Postman/Newman run against the application and MySQL: **16 requests, 25 tests, 0 failed**, covering 404, 409, every validation message, the 4-error response, InvalidMarksException through PATCH, a valid PATCH, a non-number id, broken JSON and deleting twice (204 then 404).

Built with `mvn package` and run as a jar with `spring-boot-starter-validation` (Hibernate Validator 8.0.2).

## Viva questions

1. **Why @ControllerAdvice instead of try/catch in every method?** Error handling is written once, every endpoint returns the same error format, and controllers stay short.
2. **What happens if `@Valid` is missing before `@RequestBody`?** The annotations on Student are ignored; invalid data reaches the service and is saved.
3. **Why 409 for a duplicate email and not 400?** The request itself is well-formed; it conflicts with data that already exists. 409 Conflict says exactly that.

## Result

Custom exceptions, global exception handling and request validation were implemented, giving clear and consistent error responses.

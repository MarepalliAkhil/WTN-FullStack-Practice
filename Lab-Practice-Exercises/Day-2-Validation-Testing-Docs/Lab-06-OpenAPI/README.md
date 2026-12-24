# Lab 06 - API Documentation using OpenAPI

## Aim

To integrate Springdoc OpenAPI into the Student Management application, document the GET, POST, PUT and DELETE APIs with descriptions, parameters, response codes and schemas, and execute the APIs from Swagger UI.

## Tools used

Java 17, Spring Boot 3.4.4, Springdoc OpenAPI 2.8.6, Spring Data JPA, MySQL

The application is the Lab 04 project (validation and exception handling) with API documentation added.

## Steps

**Exercise 1: Integrate Springdoc OpenAPI**

Added one dependency to `pom.xml`:

```xml
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.8.6</version>
</dependency>
```

Springdoc reads the controllers and creates:

- the OpenAPI 3 description at http://localhost:8080/v3/api-docs (JSON), saved as `docs/openapi.json`
- Swagger UI at http://localhost:8080/swagger-ui.html

General information (title, version, description, contact, server) is in `config/OpenApiConfig.java`.

**Exercises 2 and 3: Document every API** (`controller/StudentController.java`)

| Annotation | Purpose |
|---|---|
| `@Tag` | Groups the endpoints under "Students" |
| `@Operation(summary, description)` | Title and explanation of each API |
| `@Parameter(description, example)` | Explains path and query parameters |
| `@ApiResponses` / `@ApiResponse` | Every response code and the schema returned with it |
| `@Schema` (in `Student`, `ErrorResponse`) | Field descriptions, examples, min/max, read-only id |

| Method | Path | Summary | Documented responses |
|---|---|---|---|
| GET | /students | Get all students | 200 |
| GET | /students/{id} | Get a student by id | 200, 400, 404 |
| POST | /students | Add a new student | 201, 400, 409 |
| PUT | /students/{id} | Update a student | 200, 400, 404, 409 |
| PATCH | /students/{id}/marks | Change only the marks of a student | 200, 400, 404 |
| DELETE | /students/{id} | Delete a student | 204, 404 |

Schemas: **Student** (with examples such as "Ravi Kumar", "CSE", 85) and **ErrorResponse** (the error format from Lab 04).

`@Hidden` on `GlobalExceptionHandler` stops Springdoc from adding the handler's codes to every endpoint, so each endpoint shows only the responses it can really return.

## How to run

1. Start MySQL.
2. Import the project into Spring Tool Suite (Existing Maven Project).
3. Run `StudentOpenApiApplication.java` with `DB_USERNAME` and `DB_PASSWORD` (Run Configurations > Environment).
4. Open **http://localhost:8080/swagger-ui.html**

## Exercise 4: Execute the APIs in Swagger UI

1. Click an endpoint, for example **GET /students**.
2. Click **Try it out**, then **Execute**.
3. Swagger UI shows the request URL, the curl command, the response code and the response body.

For POST, edit the example body and press Execute. For DELETE, type an id.

## Output

Tested in a browser through Swagger UI against the running application and MySQL (all 9 checks passed):

| Test | Result |
|---|---|
| Title "Student Management API" 1.0.0 and 6 operations shown | Pass |
| GET /students → Execute | 200 with the students |
| POST /students with a new student | 201, and the row was found in MySQL |
| POST /students with empty name, bad email, marks 150 | 400 with the field error messages |
| DELETE /students/99 | 404 |
| Schemas section lists Student and ErrorResponse | Pass |

Screenshots: `01-swagger-ui-overview.png`, `02-get-students-executed.png`, `03-post-student-201.png`, `04-delete-missing-404.png`.

## Viva questions

1. **What is the difference between OpenAPI and Swagger UI?** OpenAPI is the standard JSON/YAML description of an API (/v3/api-docs). Swagger UI is a web page that reads that description and lets you try the API.
2. **Do I have to write the documentation by hand?** No. Springdoc generates it from the controllers and DTOs; the annotations only add descriptions, examples and response codes.
3. **Why document error responses (400, 404, 409)?** So clients such as the React and Angular apps know every possible outcome and the exact error JSON they must handle.

## Result

Springdoc OpenAPI was integrated, all CRUD APIs were documented with descriptions, parameters, response codes and schemas, and they were executed successfully from Swagger UI.

# Day 2 - Validation, Testing and API Documentation (Labs 04-06)

Today I made the Student API robust (validation and clear error messages), tested it with JUnit and Mockito, and documented it with Swagger / OpenAPI.

| Lab | Topic | Folder | What was built and checked |
|---|---|---|---|
| 04 | Exception Handling and REST API Validation | [Lab-04-Exception-Handling](Lab-04-Exception-Handling) | Custom exceptions, `@ControllerAdvice` global handler, `@Valid` with validation annotations, JSON error responses (400, 404, 409). Postman: 16 requests, 25 tests passed |
| 05 | Spring Testing and Mocking | [Lab-05-Spring-Testing](Lab-05-Spring-Testing) | 10 service tests (JUnit 5 + Mockito) and 10 controller tests (MockMvc). `mvn test`: 20 run, 0 failures |
| 06 | API Documentation using OpenAPI | [Lab-06-OpenAPI](Lab-06-OpenAPI) | Springdoc OpenAPI, `@Tag` / `@Operation` / `@ApiResponses` / `@Schema`, Swagger UI. APIs executed from Swagger UI (200, 201, 400, 404 checked) |

## What I learned

- **Error handling:** one place for all errors (`@ControllerAdvice` + `@ExceptionHandler`), and the correct status code for each error.
- **Validation:** Bean Validation (`@NotBlank`, `@Email`, `@Min`, `@Max`).
- **Unit testing:** mocks with `@Mock` / `@InjectMocks`, `when(...).thenReturn(...)`, `verify(...)`.
- **Controller testing:** `@WebMvcTest` with `MockMvc` and `@MockitoBean`.
- **API documentation:** OpenAPI annotations, and testing APIs from Swagger UI at `http://localhost:8080/swagger-ui.html`.

## How to run

Same setup as Day 1 (`DB_USERNAME` and `DB_PASSWORD` in Run Configurations → Environment).

- **Lab 05 tests:** right-click `src/test/java` → **Run As → JUnit Test**, or run `mvn test`.
- **Lab 06:** start the application and open `http://localhost:8080/swagger-ui.html`.

Details, output and viva questions are in each lab's `README.md`.

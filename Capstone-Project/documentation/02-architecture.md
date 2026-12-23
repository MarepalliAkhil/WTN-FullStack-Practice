# 2. System Architecture

![Architecture](architecture.png)

Diagram source: `architecture.dot` (Graphviz).

## Components

| Component | Port | Technology | Responsibility |
|---|---|---|---|
| `frontend` | 5173 | React 19, Vite, React Router, Axios | User interface for all three roles |
| `api-gateway` | 8080 | Spring Cloud Gateway | Single entry point. Routes `/api/**` to the services through Eureka (`lb://`) |
| `eureka-server` | 8761 | Spring Cloud Netflix Eureka | Service registry. The gateway and all services register here |
| `student-service` | 8081 | Spring Boot, Spring Data JPA, Spring Security, Kafka | Login and registration (JWT), user accounts, student profiles, verification, notifications |
| `company-service` | 8082 | Spring Boot, Spring Data JPA, Spring Security, Kafka | Companies and placement drives with eligibility rules |
| `application-service` | 8083 | Spring Boot, Spring Data JPA, Spring Security, OpenFeign, Resilience4J, Kafka | Applications, eligibility check, status pipeline, placement records and reports |
| MySQL | 3306 | MySQL 8 | One database per service (database-per-service pattern) |
| Kafka | 9092 | Apache Kafka (Docker) | Events between services |

## Communication between services

**Synchronous (OpenFeign + Spring Cloud LoadBalancer, found through Eureka):**

| Call | Purpose | Protection |
|---|---|---|
| application-service → student-service | Read the student's profile (verification, branch, CGPA, backlogs, year) for the eligibility check | Service down → **503** with a clear message (an application is never accepted without the check) |
| application-service → company-service | Read the drive's rules and status | Same; the "my applications" page uses a **Resilience4J circuit breaker** with a fallback |
| student-service → company-service | List the drives the student is eligible for | **Resilience4J circuit breaker** with a fallback (empty list + message) |

The caller's JWT is forwarded on every Feign call, so the called service applies the same user's role.

**Asynchronous (Kafka):** see [05-kafka-events.md](05-kafka-events.md).

## Security

1. **Login:** the user logs in through `student-service`. Passwords are stored only as **BCrypt** hashes.
2. **Token:** `student-service` issues a **JWT** (HMAC-SHA256, valid 60 minutes) holding the email, the role and, for students, the student ID.
3. **How the token is sent:**
   - **React app:** an **HttpOnly, SameSite=Strict cookie**. JavaScript cannot read it, which protects it from XSS, and other sites cannot send it, which protects against CSRF.
   - **Postman / Swagger:** the token is sent as `Authorization: Bearer <token>`.
4. **Checks in every service:** each service validates the JWT itself with the shared key and applies role rules (`ADMIN`, `FACULTY`, `STUDENT`). A service called directly, bypassing the gateway, is still protected.
5. **Answers:** **401** when no valid token is sent, **403** when the role is not allowed.
6. **No secrets in the code:** `JWT_SECRET`, `ADMIN_PASSWORD`, `DB_USERNAME` and `DB_PASSWORD` come from environment variables or `C:\Users\<you>\wipro-local.properties`, outside the repository.

## Resilience

When one microservice is unavailable, everything that does not need it keeps working:

| Service down | Effect |
|---|---|
| company-service | Students can still log in, see their profile, applications and notifications. Eligible drives show a fallback message, and new applications get 503 |
| application-service | Students, companies and drives still work |
| Kafka | Requests still succeed and the failed event is logged |

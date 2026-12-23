# University Placement Management System (Capstone Project)

An end-to-end full-stack microservices application that manages a university's campus placement process: student registration and profile verification, companies and placement drives, automatic eligibility checks, applications and the selection pipeline, Kafka notifications and placement reports.

Individual capstone project of the Wipro TalentNext Java Full Stack program (lab document Labs 34–40).

![Architecture](documentation/architecture.png)

## Roles

| Role | Who | Main tasks |
|---|---|---|
| ADMIN | Placement Officer | Companies, placement drives, user accounts, reports |
| FACULTY | Placement Coordinator | Verify student profiles, shortlist, select or reject applicants, reports |
| STUDENT | Final-year student | Register, maintain profile, view eligible drives, apply, track status, notifications |

## Technology

| Layer | Technology |
|---|---|
| Frontend | React 19, Vite, React Router, Axios |
| Backend | Java 17, Spring Boot 3.4, Spring Data JPA, Spring Security + JWT, Bean Validation, springdoc OpenAPI |
| Microservices | Spring Cloud: Eureka, Gateway, OpenFeign, LoadBalancer, Resilience4J circuit breaker |
| Messaging | Apache Kafka |
| Database | MySQL 8 (one database per service) |
| Testing | JUnit 5, Mockito, MockMvc, Postman, Vitest + React Testing Library |

## Folder structure

```
Capstone-Project/
├── frontend/               React application (port 5173)
├── eureka-server/          Service registry (8761)
├── api-gateway/            Spring Cloud Gateway (8080)
├── student-service/        Auth (JWT), users, students, notifications (8081)
├── company-service/        Companies and placement drives (8082)
├── application-service/    Applications, eligibility, reports (8083)
├── database/               SQL scripts
└── documentation/          Problem statement, architecture, database design, APIs, Kafka events, frontend modules
```

## Documentation

1. [Problem statement, objectives, roles, workflow, business rules](documentation/01-problem-statement.md)
2. [Architecture, communication, security, resilience](documentation/02-architecture.md)
3. [Database design (ER diagram)](documentation/03-database-design.md)
4. [REST API endpoints](documentation/04-api-endpoints.md)
5. [Kafka events](documentation/05-kafka-events.md)
6. [Frontend modules](documentation/06-frontend-modules.md)

## Progress

| Stage (lab document) | Work | Status |
|---|---|---|
| Lab 34: Setup and architecture | Project selected; problem statement; architecture diagram; frontend modules, microservices, database tables, REST endpoints and Kafka events identified; separate frontend and backend folders | done |
| Lab 35: Backend microservices | Student, Company and Application services with Spring Data JPA, MySQL, REST APIs, Postman tests | pending |
| Lab 36: Communication and security | Eureka, Gateway, OpenFeign, Spring Security, JWT, roles ADMIN / FACULTY / STUDENT, authorized and unauthorized request tests | pending |
| Lab 37: Frontend | Login, registration, dashboards, companies and drives, applications, reports; JWT kept in an HttpOnly cookie | pending |
| Lab 38: Kafka and advanced features | Kafka producers and consumers, notifications, Resilience4J circuit breaker, one-service-down tests | pending |
| Lab 39: Testing, debugging, GenAI | JUnit, Mockito, frontend form tests, Postman collection, GenAI documents | pending |
| Lab 40: Final demonstration | Final documentation, screenshots, demo | pending |

## Passwords and keys

**No password or secret key is stored in this repository.** The services read them from environment variables or from `C:\Users\<you>\wipro-local.properties`, a file outside the repository:

```properties
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
JWT_SECRET=a_long_random_text_of_at_least_32_characters
ADMIN_PASSWORD=password_for_the_first_admin_account
```

How to run the whole system will be added here once the services are built.

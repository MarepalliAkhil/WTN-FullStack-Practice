# Day 4 - Circuit Breaker, Kafka and the Backend Mini Project (Labs 11-13)

Today I made the microservices fault tolerant with Resilience4J, connected them with Apache Kafka events, and completed the backend mini project plus the GenAI exercises.

| Lab | Topic | Folder | What was built and checked |
|---|---|---|---|
| 11 | Circuit Breaker using Resilience4J | [Lab-11-Circuit-Breaker](Lab-11-Circuit-Breaker) | `@CircuitBreaker` with a fallback on Student Service's call to Course Service. Observed CLOSED → OPEN → HALF_OPEN → CLOSED (see `circuit-breaker-test-output.txt`) |
| 12 | Event-Driven Microservices using Apache Kafka | [Lab-12-Kafka](Lab-12-Kafka) | Topic `student-events` (3 partitions), producer in Student Service, consumer in Marks Service. With Kafka stopped, registration still succeeds (201) |
| 13 | GenAI and Backend Evaluation + Backend Mini Project | [Lab-13-Backend-Mini-Project](Lab-13-Backend-Mini-Project) | Full system: Eureka, Gateway, 3 services, Resilience4J, Kafka, MySQL, Swagger. 20 JUnit/Mockito tests pass; Postman: 22 requests, 30 tests passed. 4 GenAI documents in `genai/` |

## What I learned

- **Circuit breaker:** states, failure threshold, wait duration and fallback methods.
- **Kafka basics:** topics, partitions, producers, consumers and consumer groups.
- **Loose coupling:** services talk through events, so one service being down doesn't block the others.
- **GenAI with care:** used for test cases, debugging, SQL and code review, and every answer was checked by running it.

## Needed

Everything from Day 3, plus **Docker Desktop** for Kafka. In the lab folder, run:

```
docker compose up -d
```

## Start order

1. MySQL and Kafka
2. `eureka-server`
3. The three services
4. `api-gateway`

Database password: same `wipro-local.properties` file as Day 3. Each lab's `README.md` has the full steps.

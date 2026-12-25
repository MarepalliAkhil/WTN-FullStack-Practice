# Lab 10 - Spring Cloud Gateway

## Aim

To create an API Gateway, route /api/students/**, /api/courses/** and /api/marks/** to the Student, Course and Marks Services, send all requests through the gateway, test service-discovery-based routing, and compare direct service access with gateway access.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Cloud 2024.0.1 (Gateway, Netflix Eureka, OpenFeign, LoadBalancer), MySQL, Postman

## Folder structure

```
Lab-10-API-Gateway/
├── eureka-server/     8761
├── api-gateway/       8080   <- NEW: the single entry point
├── student-service/   8081
├── course-service/    8082   (+ optional 2nd copy on 8092)
├── marks-service/     8083
└── postman/API-Gateway.postman_collection.json
```

The services are the Lab 09 services; Course Service's instance endpoint is also reachable through the gateway.

## Steps

**Exercise 1: Create the API Gateway** (`api-gateway/`)

Dependencies: `spring-cloud-starter-gateway`, `spring-cloud-starter-netflix-eureka-client`, `spring-boot-starter-actuator`. Port 8080. The gateway is built on Spring WebFlux (non-blocking).

**Exercise 2: Routing** (`api-gateway/src/main/resources/application.properties`)

```properties
spring.cloud.gateway.routes[0].id=student-service
spring.cloud.gateway.routes[0].uri=lb://student-service
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/students/**
spring.cloud.gateway.routes[0].filters[0]=StripPrefix=1
```

| Gateway URL | Goes to | Path the service receives |
|---|---|---|
| /api/students/** | lb://student-service | /students/** |
| /api/courses/** | lb://course-service | /courses/** |
| /api/marks/** | lb://marks-service | /marks/** |

- `lb://` = look the service up in **Eureka** and **load-balance** between its instances.
- `StripPrefix=1` removes the first part (`/api`).

**Exercise 3: All requests through the gateway**

Clients (Postman, React, Angular) only need **http://localhost:8080**. The ports 8081–8083 can stay hidden behind it.

**Exercise 4: Service-discovery-based routing**

- `lb://` routes: the gateway never knows a host or port. Proven by load balancing: with two Course Service instances, `/api/courses/instance` is answered alternately by 8082 and 8092.
- **Discovery locator** (`spring.cloud.gateway.discovery.locator.enabled=true`): the gateway also creates a route for **every service registered in Eureka**, for example http://localhost:8080/course-service/courses/1.
- All routes can be seen at http://localhost:8080/actuator/gateway/routes.

When a service is down, the gateway answers **503** with a clear message (`ServiceUnavailableHandler.java`) instead of a generic 500:

```json
{"status":503,"error":"Service Unavailable","message":"The service for /api/marks is not running. Please try again later.","path":"/api/marks"}
```

**Exercise 5: Direct access vs gateway access**

| | Direct (http://localhost:8081/students) | Through the gateway (http://localhost:8080/api/students) |
|---|---|---|
| URLs a client must know | One host:port per service (8081, 8082, 8083) | One: localhost:8080 |
| A service moves or gets more instances | Every client must change | No client change; Eureka + `lb://` handle it |
| Load balancing | Client has to do it | Done by the gateway |
| One place for security, CORS, logging, rate limits | No, each service separately | Yes, in the gateway (JWT is added in the capstone) |
| Service down | Connection refused, no answer | 503 with a JSON message |
| Extra network hop | No | Yes (small delay) |
| Single point of failure | No | Gateway must be kept running (run several in production) |

Same data either way: GET /students/1 directly and GET /api/students/1 through the gateway return the same student.

## How to run

Start in order (each with the database settings, as on Lab 09; `wipro-local.properties` is easiest):

1. MySQL
2. `eureka-server`
3. `student-service`, `course-service`, `marks-service` (optional 2nd Course Service with `--server.port=8092`)
4. `api-gateway`
5. Wait about 30 seconds for registration, then run the Postman collection.

## Output

Postman/Newman with all services, two Course Service instances and MySQL: **17 requests, 23 tests, 0 failed** (run three times in a row):

- 9 requests through the gateway: list, get, report card, add, validation error (400 passes through), delete, and an unknown path (404).
- Discovery routes `/course-service/...` and `/student-service/...` work.
- Load balancing through the gateway reaches both instances.
- The routes page lists the three configured routes.
- The same calls made directly to 8081, 8082 and 8083 also work, for comparison.

With Marks Service stopped: `/api/marks` → 503 (message above) while `/api/students` → 200.

Right after a stopped service is started again, the gateway can take a few seconds to refresh its list of instances; wait until the service shows UP in Eureka before testing.

Screenshots: `01-eureka-with-gateway.png` (API-GATEWAY registered too), `02-students-via-gateway.png`, `03-report-via-gateway.png`.

## Viva questions

1. **Why `StripPrefix=1`?** The client calls `/api/students/1`, but the service's controller is mapped to `/students`; the filter removes `/api` before forwarding.
2. **What does `lb://student-service` mean?** Find "student-service" in Eureka and send the request to one of its instances, chosen by the load balancer.
3. **Why is the gateway a good place for security?** Every request passes through it, so authentication (such as checking a JWT) is done once instead of in every service.

## Result

An API Gateway was created with routes to all three services; all requests were sent through it, discovery-based routing and load balancing were tested, and direct access was compared with gateway access.

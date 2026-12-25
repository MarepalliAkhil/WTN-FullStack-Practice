# Day 3 - Microservices with Spring Cloud (Labs 07-10)

Today I turned the Student Management monolith into microservices, added service discovery with Eureka, service-to-service calls with OpenFeign, and a single entry point with Spring Cloud Gateway.

| Lab | Topic | Folder | What was built and checked |
|---|---|---|---|
| 07 | Introduction to Microservices | [Lab-07-Microservices-Intro](Lab-07-Microservices-Intro) | Monolith with Student, Course, Marks and Department modules; architecture and module-dependency diagrams; monolith vs microservices comparison. Postman: 12 requests, 20 tests passed |
| 08 | Convert Monolith into Microservices | [Lab-08-Monolith-To-Microservices](Lab-08-Monolith-To-Microservices) | Student (8081), Course (8082) and Marks (8083) services, each with its own database. Postman: 21 requests, 28 tests passed. Stopping one service left the others working |
| 09 | Netflix OSS and Spring Cloud | [Lab-09-Eureka-Spring-Cloud](Lab-09-Eureka-Spring-Cloud) | Eureka server (8761), registered services, OpenFeign + LoadBalancer (round robin between 2 Course Service instances), 503 when a service is down. Postman: 11 requests, 19 tests passed |
| 10 | Spring Cloud Gateway | [Lab-10-API-Gateway](Lab-10-API-Gateway) | Gateway on 8080 routing `/api/students/**`, `/api/courses/**`, `/api/marks/**` with `lb://` and a 503 JSON answer when a service is down. Postman: 17 requests, 23 tests passed |

## What I learned

- **Splitting a monolith:** each service owns its own database.
- **Service discovery:** Eureka registration and the dashboard.
- **Service-to-service calls:** OpenFeign clients and client-side load balancing.
- **API Gateway:** one entry point, route predicates, `StripPrefix`, and discovery-based routing.

## Database password for Labs 09 and 10

Create the file `C:\Users\<you>\wipro-local.properties` (outside the repository) with:

```properties
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

All services read it automatically, and it is never uploaded to GitHub.

## Start order

1. `eureka-server`
2. `student-service`, `course-service`, `marks-service`
3. `api-gateway` (Lab 10)

Each lab folder's `README.md` has the full steps, output and viva questions.

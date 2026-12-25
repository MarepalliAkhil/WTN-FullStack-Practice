# Lab 09 - Netflix OSS and Spring Cloud (Eureka, LoadBalancer, OpenFeign)

## Aim

To create a Eureka Discovery Server, register Student, Course and Marks Services with it, verify the registrations on the Eureka dashboard, and implement service-to-service communication with Spring Cloud LoadBalancer and OpenFeign.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Cloud 2024.0.1 (Netflix Eureka, OpenFeign, LoadBalancer), Spring Data JPA, MySQL, Postman

## Folder structure

```
Lab-09-Eureka-Spring-Cloud/
├── eureka-server/     port 8761   Discovery Server
├── student-service/   port 8081   student_service_db
├── course-service/    port 8082   course_service_db   (run a 2nd copy on 8092 for the LoadBalancer demo)
├── marks-service/     port 8083   marks_service_db    (calls the other two with OpenFeign)
└── postman/Eureka-Feign.postman_collection.json
```

The three services are the Lab 08 services plus Eureka registration; Marks Service also gets Feign clients.

## Steps

**Exercise 1: Eureka Discovery Server** (`eureka-server/`)

- Dependency: `spring-cloud-starter-netflix-eureka-server`
- `@EnableEurekaServer` on the main class
- Port 8761. `register-with-eureka=false` and `fetch-registry=false` because it is the registry itself.

**Exercises 2 to 4: Register the services**

Each service adds `spring-cloud-starter-netflix-eureka-client` and in `application.properties`:

```properties
spring.application.name=student-service          # the name used to find it
eureka.client.service-url.defaultZone=http://localhost:8761/eureka
eureka.instance.instance-id=${spring.application.name}:${server.port}
```

On start-up each service registers its name, IP and port, then sends a heartbeat every 30 seconds.

**Exercise 5: Verify on the dashboard**

Open http://localhost:8761. "Instances currently registered with Eureka" lists STUDENT-SERVICE, COURSE-SERVICE (2 instances) and MARKS-SERVICE, all **UP**.

The red line "SELF PRESERVATION MODE IS TURNED OFF" is expected: it was turned off (`enable-self-preservation=false`) so a stopped service disappears from the list within seconds during a demo. In production it stays on.

**Exercise 6: Service-to-service communication**

Marks Service uses **OpenFeign** clients. Only the interface is written; Feign generates the HTTP calls:

```java
@FeignClient(name = "student-service")     // a Eureka name, not a URL
public interface StudentClient {
    @GetMapping("/students/{id}")
    StudentDto getStudent(@PathVariable("id") int id);
}
```

**Spring Cloud LoadBalancer** (included with OpenFeign) asks Eureka for the instances of `course-service` and picks one per call (round robin). No host or port is written anywhere in Marks Service.

| Marks Service endpoint | What it does |
|---|---|
| POST /marks, PUT /marks/{id} | Checks the student and course **exist** by calling Student and Course Services |
| GET /marks/report/{studentId} | Report card: marks from its own DB + student name + course names from the other services |
| GET /marks/course-service-instance | Shows which Course Service instance answered (LoadBalancer demo) |

| Situation | Response |
|---|---|
| Student or course does not exist | 400 "Student 99 does not exist in Student Service" |
| Course Service not running | 503 "Course Service is not available: ..." |

## Database password (all services)

The password is never in the code. Either set `DB_USERNAME` and `DB_PASSWORD` in each Run Configuration (as before), **or** create this file once, **outside the repository**:

`C:\Users\akhim\wipro-local.properties`

```properties
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

Every service reads it automatically (`spring.config.import=optional:file:${user.home}/wipro-local.properties`), so you can just press Run.

## How to run

Start in this order and wait for each "Started ..." line:

1. MySQL
2. `eureka-server` → `EurekaServerApplication`
3. `student-service`, `course-service`, `marks-service`
4. Optional second Course Service for the LoadBalancer demo: Run Configurations → duplicate CourseServiceApplication → Arguments → Program arguments `--server.port=8092`
5. Open http://localhost:8761 and wait about 30 seconds until all show UP.
6. Run the Postman collection.

Without Spring Tool Suite, each project also has the Maven Wrapper: `mvnw spring-boot:run` in its folder (no Maven installation needed).

## Output

Postman/Newman run with all services, two Course Service instances and MySQL: **11 requests, 19 tests, 0 failed**, including:

- All three services are registered in Eureka.
- The report card for student 1 has "Ravi Kumar" (from Student Service), "Java" and "DBMS" (from Course Service), average 81.5, Pass.
- Two calls to `/marks/course-service-instance` are answered by different instances.
- Marks for student 99 or course 99 → 400 with the message from the check.

LoadBalancer, four calls in a row:

```
{"port":"8082","service":"course-service"}
{"port":"8092","service":"course-service"}
{"port":"8082","service":"course-service"}
{"port":"8092","service":"course-service"}
```

With both Course Service instances stopped:

```
GET /marks/report/1  ->  503 {"status":503,"message":"Course Service is not available: Connection refused ..."}
```

Lab 11 replaces this error with a circuit-breaker fallback.

Screenshots: `01-eureka-dashboard.png`, `02-report-card-via-feign.png`.

## Viva questions

1. **Why use service discovery instead of fixed URLs?** Services can move, scale to more instances or restart on new ports; callers only need the service name and always get a live instance.
2. **What does LoadBalancer do with two Course Service instances?** It gets both from Eureka and sends calls to them in turn (round robin), sharing the load.
3. **What does OpenFeign save us from writing?** The HTTP code: building URLs, sending the request and converting JSON to Java objects. We declare an interface and Feign implements it.

## Result

A Eureka Discovery Server was created, all three services registered and were verified on the dashboard, and Marks Service communicated with Student and Course Services through OpenFeign with client-side load balancing.

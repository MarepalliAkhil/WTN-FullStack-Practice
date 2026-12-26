# Lab 11 - Circuit Breaker using Resilience4J

## Aim

To integrate Resilience4J into Student Service, configure a circuit breaker with a failure threshold, wait duration and fallback method, simulate a Course Service failure, verify the fallback response and observe the CLOSED, OPEN and HALF_OPEN states.

## Tools used

Java 17, Spring Boot 3.4.4, Spring Cloud 2024.0.1 (Circuit Breaker Resilience4J, OpenFeign, Eureka, Gateway), Spring Boot Actuator, MySQL

## Folder structure

The Lab 10 system, with these changes in `student-service/`:

```
student-service/src/main/java/com/wipro/studentservice/
├── client/CourseClient.java                       Feign client for Course Service
├── service/CourseLookupService.java               @CircuitBreaker + fallback method
├── dto/StudentCourses.java                        the answer (with fromFallback flag)
└── controller/CircuitBreakerStateController.java  GET /students/circuit-breaker
```

New endpoint: **GET /students/{id}/courses** (or `/api/students/{id}/courses` through the gateway) returns the student and the courses of their department, which it gets by calling Course Service.

## Steps

**Exercise 1: Integrate Resilience4J**

Dependencies added to Student Service: `spring-cloud-starter-circuitbreaker-resilience4j`, `spring-boot-starter-aop` (needed for the `@CircuitBreaker` annotation), `spring-cloud-starter-openfeign` and `spring-boot-starter-actuator`.

```java
@CircuitBreaker(name = "courseService", fallbackMethod = "coursesFallback")
public StudentCourses coursesFor(Student student) {
    List<CourseDto> courses = courseClient.getCoursesByDepartment(student.getDepartment());
    return new StudentCourses(..., courses, false, "Courses loaded from Course Service");
}

public StudentCourses coursesFallback(Student student, Throwable error) {
    return new StudentCourses(..., List.of(), true, "Course Service is unavailable right now. Please try again later.");
}
```

**Exercise 2: Configuration** (`student-service/src/main/resources/application.properties`)

| Setting | Value | Meaning |
|---|---|---|
| sliding-window-type / size | COUNT_BASED, 5 | Judge the last 5 calls |
| minimum-number-of-calls | 3 | Decide only after at least 3 calls |
| **failure-rate-threshold** | **50** | 50% or more failures → OPEN |
| **wait-duration-in-open-state** | **10s** | Stay OPEN 10 s, then HALF_OPEN |
| permitted-number-of-calls-in-half-open-state | 2 | 2 test calls decide CLOSED or OPEN again |
| automatic-transition-from-open-to-half-open-enabled | true | Move to HALF_OPEN by itself after 10 s |
| **fallback method** | `coursesFallback` | Answer used when a call fails or the circuit is OPEN |
| Feign read/connect timeout | 3 s / 2 s | A slow Course Service also counts as a failure |

**The three states**

```
           failure rate >= 50%                    wait 10 s
 CLOSED  ------------------------>   OPEN   ------------------>  HALF_OPEN
 (calls go to                     (calls are NOT sent;          (2 test calls)
  Course Service)                  fallback answers at once)        |
    ^                                                               |
    +--------------- test calls succeed ----------------------------+
                     (if they fail -> back to OPEN)
```

## How to run

1. Start MySQL, `eureka-server`, `student-service`, `course-service`, `marks-service`, `api-gateway` (as on Lab 10).
2. Import `postman/Circuit-Breaker.postman_collection.json`; its description lists the steps.
3. **Exercise 3:** simulate a failure by stopping Course Service (the red square in Spring Tool Suite).
4. **Exercises 4 and 5:** send request 1 a few times and watch request 2 (state), or open:
   - http://localhost:8081/students/circuit-breaker
   - http://localhost:8081/actuator/circuitbreakerevents
   - http://localhost:8081/actuator/health

## Output

Real run (`circuit-breaker-test-output.txt`), all calls through the gateway:

```
1. Course Service running
  call 1 (normal)        HTTP 200 fallback=False courses=['Java', 'DBMS']  724ms -> state=CLOSED    failed=0
2. Course Service STOPPED
  failing call 1         HTTP 200 fallback=True  courses=[]   53ms -> state=CLOSED    failed=1
  failing call 2         HTTP 200 fallback=True  courses=[]   52ms -> state=OPEN      failed=2
  failing call 3         HTTP 200 fallback=True  courses=[]   20ms -> state=OPEN      notPermitted=1
3. Circuit OPEN: calls are not even tried
  call while OPEN 1      HTTP 200 fallback=True  courses=[]   15ms -> state=OPEN      notPermitted=2
4. Wait 11 s           -> state now: HALF_OPEN
5. Start Course Service again
  HALF_OPEN test call 1  HTTP 200 fallback=False courses=['Java', 'DBMS']  158ms -> state=HALF_OPEN
  HALF_OPEN test call 2  HTTP 200 fallback=False courses=['Java', 'DBMS']   58ms -> state=CLOSED
6. Events: CLOSED_TO_OPEN, OPEN_TO_HALF_OPEN, HALF_OPEN_TO_CLOSED
```

- **Exercise 4, fallback verified:** with Course Service down, the user still gets HTTP 200 with the student's data, an empty course list, `"fromFallback": true` and a clear message, instead of an error.
- **Exercise 5, all states observed:** CLOSED → OPEN → HALF_OPEN → CLOSED, confirmed by the circuit breaker's own event log.
- **Why OPEN after only 2 failures:** the window held 3 calls (1 success + 2 failures = 66% failed), which is at least 3 calls and above 50%.
- **While OPEN**, calls are answered in about 15–25 ms because Course Service is not even tried (`notPermittedCalls` grows). That protects Student Service from waiting on a dead service.

Screenshots: `01-fallback-response.png`, `02-circuit-open.png`, `03-actuator-health.png`.

## Viva questions

1. **Why not just retry when Course Service fails?** Retrying a dead service wastes time and threads and can overload it when it comes back. The circuit breaker stops calling it for a while and answers at once.
2. **What is the purpose of HALF_OPEN?** To test, with a few calls, whether the service has recovered before sending all traffic to it again.
3. **Why is the `@CircuitBreaker` method in a separate bean (CourseLookupService)?** The annotation works through a Spring proxy; a method called from inside the same class would skip the proxy and the circuit breaker.

## Result

Resilience4J was integrated into Student Service with a configured circuit breaker and fallback; a Course Service failure was simulated, the fallback response was verified, and the CLOSED, OPEN and HALF_OPEN states were observed.

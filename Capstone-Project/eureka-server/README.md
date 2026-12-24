# eureka-server

Service registry (Spring Cloud Netflix Eureka). The API Gateway and the three microservices register here and find each other by name (`lb://student-service`, `@FeignClient(name = "company-service")`).

| | |
|---|---|
| Port | 8761 |
| Dashboard | http://localhost:8761 |
| Database | none |

**Settings:**
- It does not register with itself.
- Self-preservation is off and stopped instances are removed every 5 seconds, which makes the "service down" demo clear.

## Run

Start this first, before the other services.

```
cd Capstone-Project\eureka-server
mvnw.cmd spring-boot:run
```

Or in Spring Tool Suite: right-click the project → **Run As → Spring Boot App**.

After the others have started, the dashboard lists `STUDENT-SERVICE`, `COMPANY-SERVICE`, `APPLICATION-SERVICE` and `API-GATEWAY`.

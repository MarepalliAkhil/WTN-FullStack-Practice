# api-gateway

Single entry point (Spring Cloud Gateway) for the React app and Postman: `http://localhost:8080/api/...`.

| Path | Routed to |
|---|---|
| `/api/auth/**`, `/api/users/**`, `/api/students/**`, `/api/notifications/**` | `lb://student-service` |
| `/api/companies/**`, `/api/drives/**` | `lb://company-service` |
| `/api/applications/**`, `/api/placement-records/**`, `/api/reports/**` | `lb://application-service` |

**How a request is routed:**
- `lb://` means the service is looked up in Eureka and load-balanced between its instances.
- `StripPrefix=1` removes `/api`.
- The `Authorization` header and the `access_token` cookie are passed on unchanged. Every service checks the JWT itself, so a service is protected even when called directly.

**When a service is down:** `ServiceUnavailableHandler` answers **503** with a JSON message, instead of a generic 500.

| | |
|---|---|
| Port | 8080 |
| Health | http://localhost:8080/actuator/health |

## Run

Start last, after Eureka and the three services.

```
cd Capstone-Project\api-gateway
mvnw.cmd spring-boot:run
```

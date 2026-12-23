# api-gateway

Single entry point (Spring Cloud Gateway). Routes `/api/auth/**`, `/api/users/**`, `/api/students/**`, `/api/notifications/**` to student-service, `/api/companies/**` and `/api/drives/**` to company-service, and `/api/applications/**`, `/api/placement-records/**`, `/api/reports/**` to application-service, using `lb://` service names from Eureka.

| | |
|---|---|
| Port | 8080 |
| Database | - |

**Status:** folder created in the setup stage (Lab 34). The code is added in the next stages; see the [Capstone README](../README.md).



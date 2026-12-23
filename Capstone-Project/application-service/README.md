# application-service

Applications with automatic eligibility checks (OpenFeign calls to student-service and company-service, Resilience4J circuit breaker), the status pipeline APPLIED → SHORTLISTED → SELECTED / REJECTED, placement records and reports. Kafka consumer of student events; producer of `application-status-changed`.

| | |
|---|---|
| Port | 8083 |
| Database | placement_application_db |

**Status:** folder created in the setup stage (Lab 34). The code is added in the next stages; see the [Capstone README](../README.md).

Endpoints: see [04-api-endpoints.md](../documentation/04-api-endpoints.md#application-service-8083).

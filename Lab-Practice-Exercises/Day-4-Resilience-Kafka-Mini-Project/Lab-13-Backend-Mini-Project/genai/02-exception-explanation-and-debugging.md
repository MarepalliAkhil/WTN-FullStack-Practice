# GenAI Exercise 2 - Explain a Spring Boot exception and suggest debugging steps

**Tool:** Claude (Anthropic)

## Exception 1 (a real one from this project)

**Prompt:** "My Spring Boot app stops with this. What does it mean and how do I fix it?"

```
APPLICATION FAILED TO START
Description:
Web server failed to start. Port 8080 was already in use.
Action:
Identify and stop the process that's listening on port 8080 or configure this application to listen on another port.
```

**Explanation:** the embedded Tomcat could not open port 8080 because another program already listens on it. The application itself and the database connection were fine; the log before this showed Hibernate connecting to MySQL 8.0.40 and creating the table.

**Debugging steps suggested:**
1. Find the process: `netstat -ano | findstr :8080`, then `tasklist /FI "PID eq <pid>"`.
2. If it is an earlier run of the same app in Spring Tool Suite, stop it (red Terminate button) or remove terminated launches.
3. If it is a Windows service that defaults to 8080, such as Jenkins or Apache Tomcat, stop it in `services.msc` and set its startup to Manual.
4. Only if 8080 must stay taken, change `server.port`. In this project the frontends and the gateway expect 8080, so freeing the port is the better fix.

**Outcome:** the port was freed, and the application then started with "Started StudentJpaApplication".

## Exception 2 (also real, found while building Lab 12)

**Prompt:** "With Kafka stopped, POST /students returns 500 and the log shows this. The student IS saved in MySQL. Why, and how should it behave?"

```
POST /students  ->  500 {"status":500,"error":"Internal Server Error","path":"/students"}
log: org.springframework.kafka.KafkaException: Send failed
```

**Explanation:** after saving the student, Student Service calls `kafkaTemplate.send(...)`. With no broker, the producer cannot fetch the topic's metadata. It waits `max.block.ms` (60 s by default; set to 3 s here), then throws. Nothing caught the exception, so the request failed with 500, even though the student was already committed to the database. The client is told "error" for something that actually succeeded.

**Debugging steps suggested:**
1. Look at the cause under "Send failed" in the full stack trace: a timeout while waiting for the broker means the producer never reached Kafka, so this is a connection problem, not a code or serialization bug.
2. Check that Kafka runs: `docker ps` (container `kafka`) and the address in `spring.kafka.bootstrap-servers` (localhost:9092).
3. Decide what the API should do when the event cannot be sent: the student is saved, so the request should succeed and the failure should be logged (or the event stored for later, the "outbox" pattern).
4. Lower `max.block.ms` so a missing broker fails fast instead of holding the request for 60 seconds.

**Fix applied (Lab 12 and 13):**
- `StudentEventProducer` catches the exception and logs "Kafka is not available, event for student 8 was not sent".
- `max.block.ms=3000`, and shorter Kafka admin timeouts, so start-up without Kafka no longer hangs (53 s → 24 s).

**Verified:** with Kafka stopped, POST /students returned **201 in 3.4 s** and the log line appeared. With Kafka running, the normal flow still passed all its tests.

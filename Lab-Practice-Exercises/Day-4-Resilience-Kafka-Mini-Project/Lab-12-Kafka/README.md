# Lab 12 - Event-Driven Microservices using Apache Kafka

## Aim

To set up Kafka, create a topic named student-events, create a Kafka producer that sends a student registration event, create a consumer that receives and displays it, and integrate Kafka with Student Service and Marks Service.

## Tools used

Java 17, Spring Boot 3.4.4, Spring for Apache Kafka 3.3, Apache Kafka 3.9 (Docker), Spring Cloud 2024.0.1, MySQL, Postman

## Workflow

```
POST /api/students ─> Student Service ─(Kafka PRODUCER)─> topic "student-events" ─(Kafka CONSUMER)─> Marks Service
   (gateway)           saves the student      StudentRegisteredEvent (JSON)    3 partitions     opens a marks sheet
```

## Folder structure

The Lab 11 system, plus:

```
Lab-12-Kafka/
├── docker-compose.yml                      Kafka broker on localhost:9092
├── student-service/.../event/
│   ├── KafkaTopicConfig.java               creates topic "student-events" (3 partitions)
│   ├── StudentRegisteredEvent.java         the event (record, sent as JSON)
│   └── StudentEventProducer.java           Kafka PRODUCER (KafkaTemplate)
├── marks-service/.../event/
│   ├── StudentRegisteredEvent.java
│   └── StudentEventConsumer.java           Kafka CONSUMER (@KafkaListener)
│   and entity/MarksSheet.java              saved when an event arrives
└── kafka-flow-output.txt                   real producer and consumer logs
```

## Steps

**Exercise 1: Set up Kafka and start the broker** (Docker Desktop must be running)

```
cd Lab-Practice-Exercises/Day-4-Resilience-Kafka-Mini-Project/Lab-12-Kafka
docker compose up -d
docker ps          (shows the "kafka" container)
```

This is the official `apache/kafka` image in KRaft mode, so no ZooKeeper is needed.

**Exercise 2: Create the topic `student-events`**

Student Service creates it automatically at start-up (`KafkaTopicConfig`, 3 partitions, 1 replica). It can also be created or checked by hand:

```
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic student-events --partitions 3 --replication-factor 1
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic student-events
```

**Exercises 3 and 4: Producer, and sending a registration event** (Student Service)

```java
kafkaTemplate.send("student-events", String.valueOf(student.getStudentId()), event);
```

- Called after a student is saved by POST /students.
- The key is the student id, so one student's events stay in order in one partition.
- The value is JSON (`JsonSerializer`).

**Exercises 5 and 6: Consumer, receiving and displaying the event** (Marks Service)

```java
@KafkaListener(topics = "${app.kafka.topic}", groupId = "marks-service")
public void onStudentRegistered(StudentRegisteredEvent event) {
    log.info("Received StudentRegisteredEvent: id={}, name={}, department={}", ...);
    marksSheetRepository.save(new MarksSheet(...));
}
```

To watch the raw messages too:

```
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic student-events --from-beginning
```

**Exercise 7: Integration with Student Service and Marks Service**

Marks Service reacts to every registration by opening a **marks sheet** for the student (table `marks_sheets`). The sheets are listed at GET /marks/sheets (`/api/marks/sheets` through the gateway). The two services never call each other for this: they are **decoupled** through Kafka.

Students added by the sample-data loader at start-up do not send events; only registrations through the API do.

**If Kafka is not running:** the student is still saved (201). The producer gives up after 3 seconds and logs "Kafka is not available, event for student 8 was not sent", and start-up does not hang. (A production system would store unsent events and resend them later, the "outbox pattern".)

## How to run

1. Start Docker Desktop, then `docker compose up -d` in `Lab-Practice-Exercises/Day-4-Resilience-Kafka-Mini-Project/Lab-12-Kafka`.
2. Start MySQL, `eureka-server`, `student-service`, `course-service`, `marks-service`, `api-gateway` (database password from `wipro-local.properties` or environment variables, as on Lab 09).
3. Run `postman/Kafka-Events.postman_collection.json`.

## Output

Real run (`kafka-flow-output.txt`):

```
=== Student Service (producer)
Sent StudentRegisteredEvent for student 4 to student-events partition 1 offset 0
Sent StudentRegisteredEvent for student 5 to student-events partition 0 offset 0
=== Marks Service (consumer)
marks-service: partitions assigned: [student-events-0, student-events-1, student-events-2]
Received StudentRegisteredEvent: id=4, name=Anil Reddy, department=IT
Received StudentRegisteredEvent: id=5, name=Bhavya Sri, department=CSE
```

GET /api/marks/sheets after the two registrations:

```json
[{"studentId":4,"studentName":"Anil Reddy","department":"IT","registeredAt":"2026-12-19T15:40:06","receivedAt":"2026-12-19T15:40:07"},
 {"studentId":5,"studentName":"Bhavya Sri","department":"CSE","registeredAt":"2026-12-19T15:40:06","receivedAt":"2026-12-19T15:40:07"}]
```

Postman/Newman: **4 requests, 5 tests, 0 failed** (twice). A new registration appears in Marks Service's sheets; an invalid student (400) sends no event.

Testing note: Docker images cannot be downloaded in my workspace, so these runs used a real Kafka 3.9 broker started from Spring's Kafka test library. On your PC the `docker-compose.yml` above starts the same Kafka version.

Screenshot: `01-marks-sheets-from-kafka.png`.

## Viva questions

1. **Why use Kafka here instead of Student Service calling Marks Service directly?** Student Service does not wait for, or even know about, Marks Service; if Marks Service is down, the events wait in the topic and are processed when it starts.
2. **What is a consumer group?** Consumers with the same `groupId` share a topic's partitions, so each event is processed once per group. More instances of Marks Service would split the 3 partitions.
3. **What happens to old events when Marks Service restarts?** Kafka remembers the group's last offset; Marks Service continues from where it stopped (`auto-offset-reset=earliest` applies only the first time).

## Result

Kafka was set up, the student-events topic was created, a producer in Student Service sent registration events, and a consumer in Marks Service received, displayed and acted on them.

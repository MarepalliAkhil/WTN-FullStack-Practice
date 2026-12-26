package com.wipro.placement.application.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

// Kafka PRODUCER. Events are sent only AFTER the database transaction commits, so no event is ever
// sent for data that was rolled back. If Kafka is not reachable, the error is logged and the
// request still succeeds (the data is already saved).
@Component
public class EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(EventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(String topic, Object key, Object event) {
        Runnable send = () -> send(topic, String.valueOf(key), event);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send.run();
                }
            });
        } else {
            send.run();
        }
    }

    private void send(String topic, String key, Object event) {
        try {
            kafkaTemplate.send(topic, key, event).whenComplete((result, error) -> {
                if (error != null) {
                    log.error("Could not send {} to {}: {}", event.getClass().getSimpleName(), topic, error.getMessage());
                } else {
                    log.info("Sent {} (key {}) to {} partition {} offset {}", event.getClass().getSimpleName(), key,
                            topic, result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            log.error("Kafka is not available, {} (key {}) was not sent to {}: {}",
                    event.getClass().getSimpleName(), key, topic, e.getMessage());
        }
    }
}

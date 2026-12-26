package com.wipro.placement.application.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Topics this service publishes to: created at start-up if they do not exist (3 partitions each)
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic applicationStatusChangedTopic() {
        return TopicBuilder.name(Topics.APPLICATION_STATUS_CHANGED).partitions(3).replicas(1).build();
    }
}

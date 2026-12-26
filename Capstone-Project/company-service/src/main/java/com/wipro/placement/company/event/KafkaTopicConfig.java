package com.wipro.placement.company.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Topics this service publishes to: created at start-up if they do not exist (3 partitions each)
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic drivePublishedTopic() {
        return TopicBuilder.name(Topics.DRIVE_PUBLISHED).partitions(3).replicas(1).build();
    }
}

package com.wipro.placement.student.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Topics this service publishes to: created at start-up if they do not exist (3 partitions each)
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic studentRegisteredTopic() {
        return TopicBuilder.name(Topics.STUDENT_REGISTERED).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic studentUpdatedTopic() {
        return TopicBuilder.name(Topics.STUDENT_UPDATED).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic studentDeletedTopic() {
        return TopicBuilder.name(Topics.STUDENT_DELETED).partitions(3).replicas(1).build();
    }
}

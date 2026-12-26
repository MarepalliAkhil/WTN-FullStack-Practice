package com.wipro.studentservice.event;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Exercise 2 (Day 12): creates the topic "student-events" at startup if it does not exist
@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic studentEventsTopic(@Value("${app.kafka.topic}") String topic) {
        return TopicBuilder.name(topic).partitions(3).replicas(1).build();
    }
}

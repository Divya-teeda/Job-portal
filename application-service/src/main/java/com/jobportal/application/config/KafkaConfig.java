package com.jobportal.application.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_APPLICATION_CREATED = "application-created";
    public static final String TOPIC_APPLICATION_STATUS_UPDATED = "application-status-updated";

    @Bean
    public NewTopic applicationCreatedTopic() {
        return TopicBuilder.name(TOPIC_APPLICATION_CREATED).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic applicationStatusUpdatedTopic() {
        return TopicBuilder.name(TOPIC_APPLICATION_STATUS_UPDATED).partitions(3).replicas(1).build();
    }
}

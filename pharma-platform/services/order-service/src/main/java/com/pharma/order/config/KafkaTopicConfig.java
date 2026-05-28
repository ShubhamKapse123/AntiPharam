package com.pharma.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name("pharma.order.created")
                .partitions(6)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderApprovedTopic() {
        return TopicBuilder.name("pharma.order.approved")
                .partitions(6)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderFulfilledTopic() {
        return TopicBuilder.name("pharma.order.fulfilled")
                .partitions(6)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder.name("pharma.order.cancelled")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderFailedTopic() {
        return TopicBuilder.name("pharma.order.failed")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic orderCreatedDltTopic() {
        return TopicBuilder.name("pharma.order.created.DLT")
                .partitions(3)
                .replicas(1)
                .build();
    }
}

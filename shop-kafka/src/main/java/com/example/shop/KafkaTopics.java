package com.example.shop;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopics {

    public static final String ORDERS = "orders";
    public static final String ORDERS_DLT = "orders-dlt";

    @Bean
    NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic ordersDeadLetterTopic() {
        return TopicBuilder.name(ORDERS_DLT).partitions(3).replicas(1).build();
    }
}

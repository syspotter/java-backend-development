package com.example.shop;

import java.nio.charset.StandardCharsets;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

@Component
public class OrderListeners {

    private static final Logger log = LoggerFactory.getLogger(OrderListeners.class);

    @KafkaListener(id = "shipping", topics = KafkaTopics.ORDERS, concurrency = "3")
    void ship(ConsumerRecord<String, OrderPlaced> record) {
        OrderPlaced order = record.value();
        log.info("shipping {} for {} (partition {}, offset {})",
                order.orderId(), order.customerId(), record.partition(), record.offset());
        if (order.amountPaise() <= 0) {
            throw new IllegalArgumentException("amount must be positive, was " + order.amountPaise());
        }
    }

    @KafkaListener(id = "billing", topics = KafkaTopics.ORDERS)
    void bill(OrderPlaced order) {
        log.info("billing {} for {} paise", order.orderId(), order.amountPaise());
    }

    @KafkaListener(id = "dlt-audit", topics = KafkaTopics.ORDERS_DLT)
    void deadLetter(ConsumerRecord<String, OrderPlaced> record) {
        log.warn("dead letter {}: {}", record.value().orderId(), header(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE));
    }

    private static String header(ConsumerRecord<?, ?> record, String name) {
        Header header = record.headers().lastHeader(name);
        return header == null ? "-" : new String(header.value(), StandardCharsets.UTF_8);
    }
}

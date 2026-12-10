package com.example.shop;

import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

@Service
public class OrderEvents {

    private static final Logger log = LoggerFactory.getLogger(OrderEvents.class);

    private final KafkaTemplate<String, OrderPlaced> kafka;

    public OrderEvents(KafkaTemplate<String, OrderPlaced> kafka) {
        this.kafka = kafka;
    }

    public CompletableFuture<SendResult<String, OrderPlaced>> publish(OrderPlaced event) {
        return kafka.send(KafkaTopics.ORDERS, event.customerId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("could not send {}", event.orderId(), ex);
                        return;
                    }
                    RecordMetadata meta = result.getRecordMetadata();
                    log.info("sent {} key={} to partition {} at offset {}",
                            event.orderId(), event.customerId(), meta.partition(), meta.offset());
                });
    }
}

package com.example.shop;

import java.util.concurrent.atomic.AtomicInteger;

import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    private final AtomicInteger nextId = new AtomicInteger(100);
    private final OrderEvents events;

    public OrderController(OrderEvents events) {
        this.events = events;
    }

    @PostMapping("/api/orders")
    ResponseEntity<Accepted> place(@RequestBody NewOrder request) {
        var event = new OrderPlaced("ORD-" + nextId.incrementAndGet(), request.customerId(), request.amountPaise());
        RecordMetadata meta = events.publish(event).join().getRecordMetadata();
        return ResponseEntity.accepted().body(new Accepted(event.orderId(), meta.partition(), meta.offset()));
    }

    record NewOrder(String customerId, long amountPaise) {
    }

    record Accepted(String orderId, int partition, long offset) {
    }
}

package com.example.shop;

import java.time.Clock;
import java.time.LocalTime;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class OrderService {

    private final Notifier notifier;
    private final Clock clock;

    public OrderService(Notifier notifier, Clock clock) {
        this.notifier = notifier;
        this.clock = clock;
        System.out.println("  OrderService created with " + notifier.getClass().getSimpleName());
    }

    @PostConstruct
    void ready() {
        System.out.println("  OrderService ready");
    }

    @PreDestroy
    void shutdown() {
        System.out.println("  OrderService shutting down");
    }

    public void place(String customer) {
        notifier.send(customer, "order placed at " + LocalTime.now(clock));
    }
}

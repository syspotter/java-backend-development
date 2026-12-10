package com.example.shop;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final AtomicInteger nextId = new AtomicInteger(100);

    @LogExecutionTime
    @Audited(action = "ORDER_PLACED")
    public String place(String customer, long amountPaise) {
        if (amountPaise <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        sleep(20); // stands in for saving the order
        return "ORD-" + nextId.incrementAndGet();
    }

    @LogExecutionTime
    public List<String> placeAll(String customer, List<Long> amounts) {
        return amounts.stream().map(amount -> place(customer, amount)).toList();
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

package com.example.shop;

import java.time.Instant;

public record Order(String id, String customer, long totalPaise, String paymentId, Instant placedAt) {

    public Order withId(String newId) {
        return new Order(newId, customer, totalPaise, paymentId, placedAt);
    }
}

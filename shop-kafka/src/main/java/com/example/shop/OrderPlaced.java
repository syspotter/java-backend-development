package com.example.shop;

public record OrderPlaced(String orderId, String customerId, long amountPaise) {
}

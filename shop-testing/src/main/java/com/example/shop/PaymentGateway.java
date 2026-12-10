package com.example.shop;

public interface PaymentGateway {

    PaymentResult charge(String customer, long amountPaise);

    record PaymentResult(boolean approved, String paymentId) {
    }
}

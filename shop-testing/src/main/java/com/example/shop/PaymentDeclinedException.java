package com.example.shop;

public class PaymentDeclinedException extends RuntimeException {

    public PaymentDeclinedException(String customer) {
        super("payment declined for " + customer);
    }
}

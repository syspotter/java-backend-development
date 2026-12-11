package com.example.shop;

public record PaymentMethod(String name) {

    public String pay(int amount) {
        return "paid " + amount + " by " + name;
    }
}

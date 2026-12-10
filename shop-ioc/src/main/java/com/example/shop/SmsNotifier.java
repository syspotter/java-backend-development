package com.example.shop;

import org.springframework.stereotype.Component;

@Component
public class SmsNotifier implements Notifier {

    @Override
    public void send(String to, String message) {
        System.out.println("  sms to " + to + ": " + message);
    }
}

package com.example.shop;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class EmailNotifier implements Notifier {

    @Override
    public void send(String to, String message) {
        System.out.println("  email to " + to + ": " + message);
    }
}

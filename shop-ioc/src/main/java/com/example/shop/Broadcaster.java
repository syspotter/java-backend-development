package com.example.shop;

import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Broadcaster {

    private final List<Notifier> notifiers;

    public Broadcaster(List<Notifier> notifiers) {
        this.notifiers = notifiers;
    }

    public void announce(String message) {
        notifiers.forEach(notifier -> notifier.send("everyone", message));
    }
}

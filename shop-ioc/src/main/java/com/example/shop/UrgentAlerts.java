package com.example.shop;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class UrgentAlerts {

    private final Notifier notifier;

    public UrgentAlerts(@Qualifier("smsNotifier") Notifier notifier) {
        this.notifier = notifier;
    }

    public void stockLow(String sku) {
        notifier.send("warehouse", sku + " is running low");
    }
}

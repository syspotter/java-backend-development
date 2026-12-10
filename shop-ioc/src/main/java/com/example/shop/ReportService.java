package com.example.shop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Setter injection: for an optional dependency.
@Service
public class ReportService {

    private Notifier notifier = (to, message) -> { }; // default: send nothing

    @Autowired(required = false)
    public void setNotifier(Notifier notifier) {
        this.notifier = notifier;
    }

    public void dailyReport() {
        notifier.send("manager", "daily report ready");
    }
}

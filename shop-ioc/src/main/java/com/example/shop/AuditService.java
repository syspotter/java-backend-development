package com.example.shop;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Field injection: works, but avoid it.
@Service
public class AuditService {

    @Autowired
    private Notifier notifier;

    public void record(String event) {
        notifier.send("auditor", event);
    }
}

package com.example.shop;

public class AuditLog {

    public void open() {
        System.out.println("  audit log opened");
    }

    public void record(String event) {
        System.out.println("  audit: " + event);
    }

    public void close() {
        System.out.println("  audit log closed");
    }
}

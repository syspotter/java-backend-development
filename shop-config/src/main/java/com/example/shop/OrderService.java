package com.example.shop;

import java.util.List;

public class OrderService {

    private final Catalog catalog;
    private final Inventory inventory;
    private final List<PaymentMethod> payments;
    private final AuditLog auditLog;

    public OrderService(Catalog catalog, Inventory inventory,
                        List<PaymentMethod> payments, AuditLog auditLog) {
        this.catalog = catalog;
        this.inventory = inventory;
        this.payments = payments;
        this.auditLog = auditLog;
    }

    public String place(String sku, int quantity, String method) {
        PaymentMethod payment = payments.stream()
                .filter(p -> p.name().equals(method))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown payment method: " + method));
        int left = inventory.reserve(sku, quantity);
        auditLog.record(quantity + " x " + sku + " reserved, " + left + " left");
        return payment.pay(catalog.price(sku) * quantity);
    }
}

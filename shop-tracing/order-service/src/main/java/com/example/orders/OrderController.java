package com.example.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;

@RestController
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final InventoryClient inventory;
    private final Pricing pricing;
    private final Tracer tracer;

    public OrderController(InventoryClient inventory, Pricing pricing, Tracer tracer) {
        this.inventory = inventory;
        this.pricing = pricing;
        this.tracer = tracer;
    }

    @PostMapping("/api/orders")
    OrderResult place(@RequestBody NewOrder order) {
        log.info("placing order: {} x {}", order.quantity(), order.sku());
        InventoryClient.Stock stock = inventory.stock(order.sku());
        if (stock.available() < order.quantity()) {
            log.warn("only {} of {} in stock", stock.available(), order.sku());
            return new OrderResult(order.sku(), order.quantity(), "OUT_OF_STOCK", 0, traceId());
        }
        long total = pricing.total(order.sku(), order.quantity(), stock.unitPaise());
        log.info("order accepted, total {} paise", total);
        return new OrderResult(order.sku(), order.quantity(), "ACCEPTED", total, traceId());
    }

    private String traceId() {
        Span span = tracer.currentSpan();
        return span == null ? "none" : span.context().traceId();
    }

    record NewOrder(String sku, int quantity) {
    }

    record OrderResult(String sku, int quantity, String status, long totalPaise, String traceId) {
    }
}

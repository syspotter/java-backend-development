package com.example.shop.config;

import com.example.shop.AuditLog;
import com.example.shop.Catalog;
import com.example.shop.Inventory;
import com.example.shop.OrderService;
import com.example.shop.PaymentMethod;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StoreConfig {

    @Bean
    public Catalog catalog() {
        return new Catalog(Map.of("PEN-7", 120, "BOOK-2", 450));
    }

    @Bean
    public Inventory inventory() {
        return new Inventory(Map.of("PEN-7", 10, "BOOK-2", 1));
    }

    @Bean(name = {"auditLog", "audit"}, initMethod = "open")
    public AuditLog auditLog() {
        return new AuditLog();
    }

    @Bean
    public OrderService orderService(Catalog catalog, Inventory inventory,
                                     List<PaymentMethod> payments, AuditLog auditLog) {
        return new OrderService(catalog, inventory, payments, auditLog);
    }
}

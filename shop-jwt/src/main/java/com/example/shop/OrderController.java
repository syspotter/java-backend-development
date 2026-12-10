package com.example.shop;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {

    @GetMapping("/api/orders")
    MyOrders myOrders(@AuthenticationPrincipal Jwt jwt) {
        return new MyOrders(jwt.getSubject(), List.of("ORD-1", "ORD-3", "ORD-8"), jwt.getExpiresAt().toString());
    }

    @GetMapping("/api/admin/report")
    Report report(@AuthenticationPrincipal Jwt jwt) {
        return new Report(jwt.getSubject(), 8, 845_000);
    }

    record MyOrders(String customer, List<String> orderIds, String tokenExpiresAt) {
    }

    record Report(String requestedBy, int orders, long revenuePaise) {
    }
}

package com.example.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class InventoryClient {

    private final RestClient http;

    public InventoryClient(RestClient.Builder builder, @Value("${shop.inventory-url}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    public Stock stock(String sku) {
        return http.get().uri("/api/stock/{sku}", sku).retrieve().body(Stock.class);
    }

    public record Stock(String sku, int available, long unitPaise) {
    }
}

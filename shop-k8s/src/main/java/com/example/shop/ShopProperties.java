package com.example.shop;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "shop")
public record ShopProperties(String greeting, int discountPercent, Payment payment) {

    public record Payment(String apiKey) {
    }
}

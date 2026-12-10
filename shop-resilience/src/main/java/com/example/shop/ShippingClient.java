package com.example.shop;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ShippingClient {

    private final RestClient http;

    public ShippingClient(RestClient.Builder builder, @Value("${shop.shipping-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(500));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.http = builder.baseUrl(baseUrl).requestFactory(factory).build();
    }

    public int quoteDays(String pincode) {
        return http.get()
                .uri("/quotes?pincode={pincode}", pincode)
                .retrieve()
                .body(Quote.class)
                .days();
    }

    record Quote(int days) {
    }
}

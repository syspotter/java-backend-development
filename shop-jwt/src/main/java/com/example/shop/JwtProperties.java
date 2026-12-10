package com.example.shop;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("shop.jwt")
public record JwtProperties(String secret, String issuer, Duration ttl) {
}

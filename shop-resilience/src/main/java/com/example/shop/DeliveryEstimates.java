package com.example.shop;

import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Service
public class DeliveryEstimates {

    private static final int STANDARD_DAYS = 7;

    private final ShippingClient shipping;

    public DeliveryEstimates(ShippingClient shipping) {
        this.shipping = shipping;
    }

    @Retry(name = "shipping", fallbackMethod = "standardEstimate")
    @CircuitBreaker(name = "shipping")
    public Estimate estimate(String pincode) {
        return new Estimate(pincode, shipping.quoteDays(pincode), "live");
    }

    private Estimate standardEstimate(String pincode, Exception ex) {
        return new Estimate(pincode, STANDARD_DAYS, "fallback: " + ex.getClass().getSimpleName());
    }

    public record Estimate(String pincode, int days, String source) {
    }
}

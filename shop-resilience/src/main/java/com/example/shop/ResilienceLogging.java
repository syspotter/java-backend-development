package com.example.shop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;

@Component
public class ResilienceLogging {

    private static final Logger log = LoggerFactory.getLogger(ResilienceLogging.class);

    public ResilienceLogging(CircuitBreakerRegistry circuitBreakers, RetryRegistry retries) {
        circuitBreakers.circuitBreaker("shipping").getEventPublisher()
                .onStateTransition(e -> log.info("circuit shipping: {}", e.getStateTransition()));
        retries.retry("shipping").getEventPublisher()
                .onRetry(e -> log.info("retry {} after {}", e.getNumberOfRetryAttempts(), e.getLastThrowable().toString()));
    }
}

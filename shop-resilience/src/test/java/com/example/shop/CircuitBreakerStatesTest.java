package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker.State;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;

class CircuitBreakerStatesTest {

    @Test
    void opensAfterFailuresAndClosesAfterATrialCall() throws InterruptedException {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMillis(100))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build();
        CircuitBreaker breaker = CircuitBreaker.of("test", config);

        Supplier<String> failing = CircuitBreaker.decorateSupplier(breaker, () -> {
            throw new IllegalStateException("down");
        });
        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(failing::get).isInstanceOf(IllegalStateException.class);
        }
        assertThat(breaker.getState()).isEqualTo(State.OPEN);
        assertThatThrownBy(failing::get).isInstanceOf(CallNotPermittedException.class);
        assertThat(breaker.getMetrics().getNumberOfNotPermittedCalls()).isEqualTo(1);

        Thread.sleep(150);
        Supplier<String> working = CircuitBreaker.decorateSupplier(breaker, () -> "ok");
        assertThat(working.get()).isEqualTo("ok");
        assertThat(breaker.getState()).isEqualTo(State.CLOSED);
    }
}

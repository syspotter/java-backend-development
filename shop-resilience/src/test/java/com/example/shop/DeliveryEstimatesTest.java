package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

@SpringBootTest
class DeliveryEstimatesTest {

    @Autowired
    DeliveryEstimates estimates;

    @Autowired
    CircuitBreakerRegistry registry;

    @MockitoBean
    ShippingClient shipping;

    CircuitBreaker breaker;

    @BeforeEach
    void closeCircuit() {
        breaker = registry.circuitBreaker("shipping");
        breaker.reset();
    }

    @Test
    void liveQuoteWhenShippingAnswers() {
        when(shipping.quoteDays("560001")).thenReturn(2);

        assertThat(estimates.estimate("560001"))
                .isEqualTo(new DeliveryEstimates.Estimate("560001", 2, "live"));
    }

    @Test
    void serverErrorsAreRetriedThenFallBack() {
        when(shipping.quoteDays(anyString())).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE));

        assertThat(estimates.estimate("560001").days()).isEqualTo(7);
        verify(shipping, times(3)).quoteDays("560001");
    }

    @Test
    void openCircuitStopsCallingShipping() {
        when(shipping.quoteDays(anyString())).thenThrow(new HttpServerErrorException(HttpStatus.SERVICE_UNAVAILABLE));
        estimates.estimate("560001");
        estimates.estimate("560001");
        assertThat(breaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        clearInvocations(shipping);
        assertThat(estimates.estimate("560001").source()).isEqualTo("fallback: CallNotPermittedException");
        verifyNoInteractions(shipping);
    }

    @Test
    void clientErrorsAreNeitherRetriedNorCounted() {
        when(shipping.quoteDays(anyString())).thenThrow(new HttpClientErrorException(HttpStatus.BAD_REQUEST));

        estimates.estimate("bad");
        verify(shipping, times(1)).quoteDays("bad");
        assertThat(breaker.getMetrics().getNumberOfFailedCalls()).isZero();
    }
}

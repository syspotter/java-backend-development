package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import io.micrometer.observation.tck.TestObservationRegistry;

class PricingTest {

    @Test
    void standardOrderIsObservedWithRuleAndSku() {
        TestObservationRegistry registry = TestObservationRegistry.create();
        Pricing pricing = new Pricing(registry);

        assertThat(pricing.total("BOOK-1", 2, 49_900)).isEqualTo(99_800);

        assertThat(registry)
                .hasObservationWithNameEqualTo("order.pricing")
                .that()
                .hasBeenStarted()
                .hasBeenStopped()
                .hasLowCardinalityKeyValue("rule", "standard")
                .hasHighCardinalityKeyValue("sku", "BOOK-1");
    }

    @Test
    void bulkOrderGetsTenPercentOff() {
        TestObservationRegistry registry = TestObservationRegistry.create();
        Pricing pricing = new Pricing(registry);

        assertThat(pricing.total("BOOK-1", 12, 49_900)).isEqualTo(538_920);

        assertThat(registry)
                .hasObservationWithNameEqualTo("order.pricing")
                .that()
                .hasLowCardinalityKeyValue("rule", "bulk");
    }
}

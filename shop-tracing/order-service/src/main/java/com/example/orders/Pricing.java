package com.example.orders;

import org.springframework.stereotype.Component;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

@Component
public class Pricing {

    private final ObservationRegistry observations;

    public Pricing(ObservationRegistry observations) {
        this.observations = observations;
    }

    public long total(String sku, int quantity, long unitPaise) {
        String rule = quantity >= 10 ? "bulk" : "standard";
        return Observation.createNotStarted("order.pricing", observations)
                .lowCardinalityKeyValue("rule", rule)
                .highCardinalityKeyValue("sku", sku)
                .observe(() -> {
                    long total = quantity * unitPaise;
                    return rule.equals("bulk") ? total * 90 / 100 : total;
                });
    }
}

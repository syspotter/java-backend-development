package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

// A plain unit test: no Spring, just constructor injection by hand.
class OrderServiceTest {

    @Test
    void placingAnOrderSendsOneNotification() {
        List<String> sent = new ArrayList<>();
        Notifier fake = (to, message) -> sent.add(to + ": " + message);
        Clock clock = Clock.fixed(Instant.parse("2026-12-10T09:15:00Z"), ZoneOffset.UTC);

        new OrderService(fake, clock).place("asha");

        assertThat(sent).containsExactly("asha: order placed at 09:15");
    }
}

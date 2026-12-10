package com.example.shop;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan
public class AppConfig {

    // Clock is a JDK class we cannot annotate, so a @Bean method creates it.
    // It is fixed at 10:30 so the output is the same on every run.
    @Bean
    Clock clock() {
        return Clock.fixed(LocalDateTime.of(2026, 12, 10, 10, 30).toInstant(ZoneOffset.ofHoursMinutes(5, 30)),
                ZoneId.of("Asia/Kolkata"));
    }
}

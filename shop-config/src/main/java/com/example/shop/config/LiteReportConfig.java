package com.example.shop.config;

import com.example.shop.Report;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class LiteReportConfig {

    @Bean
    public Clock clock() {
        System.out.println("  clock() called");
        return Clock.fixed(Instant.parse("2026-12-11T10:30:00Z"), ZoneOffset.UTC);
    }

    @Bean
    public Report dailyReport() {
        return new Report("daily", clock());
    }

    @Bean
    public Report weeklyReport() {
        return new Report("weekly", clock());
    }
}

package com.example.shop.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({StoreConfig.class, ReportConfig.class, PaymentRegistrar.class})
public class AppConfig {
}

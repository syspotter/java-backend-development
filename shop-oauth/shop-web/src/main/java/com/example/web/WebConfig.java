package com.example.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.client.RestClient;

@Configuration
public class WebConfig {

    @Bean
    SecurityFilterChain web(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2Login(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    RestClient ordersApi(RestClient.Builder builder, OAuth2AuthorizedClientManager authorizedClients,
                         @Value("${shop.orders-api}") String ordersApiUrl) {
        return builder
                .baseUrl(ordersApiUrl)
                .requestInterceptor(new OAuth2ClientHttpRequestInterceptor(authorizedClients))
                .build();
    }
}

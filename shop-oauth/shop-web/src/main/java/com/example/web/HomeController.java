package com.example.web;

import static org.springframework.security.oauth2.client.web.client.RequestAttributeClientRegistrationIdResolver.clientRegistrationId;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

@RestController
public class HomeController {

    private final RestClient ordersApi;

    public HomeController(RestClient ordersApi) {
        this.ordersApi = ordersApi;
    }

    @GetMapping("/")
    String home(@AuthenticationPrincipal OidcUser user) {
        String orders = ordersApi.get()
                .uri("/api/orders")
                .attributes(clientRegistrationId("shop"))
                .retrieve()
                .body(String.class);
        return "Hello " + user.getSubject()
                + "\nID token issued by " + user.getIssuer()
                + "\nOrders API says: " + orders;
    }
}

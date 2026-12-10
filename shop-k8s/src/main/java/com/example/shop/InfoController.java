package com.example.shop;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    private final ShopProperties shop;

    public InfoController(ShopProperties shop) {
        this.shop = shop;
    }

    @GetMapping("/api/info")
    public Info info() {
        String key = shop.payment().apiKey();
        return new Info(
                System.getenv().getOrDefault("HOSTNAME", "local"),
                shop.greeting(),
                shop.discountPercent(),
                key.isEmpty() ? "not set" : "set, ends in " + key.substring(Math.max(0, key.length() - 4)));
    }

    public record Info(String pod, String greeting, int discountPercent, String paymentApiKey) {
    }
}

package com.example.shop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ShopK8sApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopK8sApplication.class, args);
    }
}

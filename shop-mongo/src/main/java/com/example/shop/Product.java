package com.example.shop;

import java.util.List;
import java.util.Map;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "products")
public record Product(
        @Id String id,
        String name,
        @Indexed String category,
        long pricePaise,
        List<String> tags,
        Map<String, String> attributes,
        List<Review> reviews) {

    public record Review(String author, int stars, String text) {
    }
}

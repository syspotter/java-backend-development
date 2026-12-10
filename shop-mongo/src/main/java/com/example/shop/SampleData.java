package com.example.shop;

import java.util.List;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Inserts four products the first time the application starts with an empty collection.
@Component
public class SampleData implements CommandLineRunner {

    private final ProductRepository repository;

    public SampleData(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Product(null, "Java Book", "books", 49_900, List.of("java", "programming"),
                        Map.of("author", "Asha Rao", "pages", "420"), List.of()),
                new Product(null, "Spring in Practice", "books", 59_900, List.of("java", "spring"),
                        Map.of("author", "Ravi Iyer", "pages", "380"), List.of()),
                new Product(null, "Notebook", "stationery", 12_000, List.of("paper"),
                        Map.of("pages", "200"), List.of()),
                new Product(null, "Pen", "stationery", 2_500, List.of("ink"),
                        Map.of("colour", "blue"), List.of())));
    }
}

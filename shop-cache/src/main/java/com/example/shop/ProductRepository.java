package com.example.shop;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

// Stands in for a database: every read takes 300 ms.
@Repository
public class ProductRepository {

    private static final Logger log = LoggerFactory.getLogger(ProductRepository.class);

    private final Map<Long, Product> rows = new ConcurrentHashMap<>();

    public ProductRepository() {
        save(new Product(1, "Java Book", 49_900));
        save(new Product(2, "Notebook", 12_000));
        save(new Product(3, "Pen", 2_500));
    }

    public Optional<Product> findById(long id) {
        log.info("loading product {} from the database", id);
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return Optional.ofNullable(rows.get(id));
    }

    public Product save(Product product) {
        rows.put(product.id(), product);
        return product;
    }

    public void deleteById(long id) {
        rows.remove(id);
    }
}

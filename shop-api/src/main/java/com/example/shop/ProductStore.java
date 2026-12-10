package com.example.shop;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class ProductStore {

    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong();

    public ProductStore() {
        add(new ProductRequest("Java Book", 49_900));
        add(new ProductRequest("Notebook", 12_000));
        add(new ProductRequest("Pen", 2_500));
    }

    public List<Product> findAll() {
        return products.values().stream()
                .sorted(Comparator.comparingLong(Product::id))
                .toList();
    }

    public Optional<Product> findById(long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product add(ProductRequest request) {
        long id = nextId.incrementAndGet();
        Product product = new Product(id, request.name(), request.pricePaise());
        products.put(id, product);
        return product;
    }

    public Optional<Product> replace(long id, ProductRequest request) {
        return Optional.ofNullable(products.computeIfPresent(id,
                (key, old) -> new Product(id, request.name(), request.pricePaise())));
    }

    public boolean remove(long id) {
        return products.remove(id) != null;
    }
}

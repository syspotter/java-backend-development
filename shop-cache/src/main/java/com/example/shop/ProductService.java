package com.example.shop;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Cacheable(cacheNames = "products", key = "#id")
    public Product get(long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @CachePut(cacheNames = "products", key = "#id")
    public Product changePrice(long id, long pricePaise) {
        Product current = repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        return repository.save(new Product(id, current.name(), pricePaise));
    }

    @CacheEvict(cacheNames = "products", key = "#id")
    public void delete(long id) {
        repository.deleteById(id);
    }
}

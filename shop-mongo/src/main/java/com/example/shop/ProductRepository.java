package com.example.shop;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByCategoryOrderByPricePaise(String category);

    List<Product> findByTags(String tag);

    List<Product> findByPricePaiseLessThanEqualOrderByPricePaise(long maxPricePaise);

    @Query("{ 'attributes.author': ?0 }")
    List<Product> findByAuthor(String author);
}

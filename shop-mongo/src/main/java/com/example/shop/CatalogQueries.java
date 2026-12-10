package com.example.shop;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;
import static org.springframework.data.mongodb.core.query.Criteria.where;

import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

// Operations that need MongoTemplate rather than a repository method.
@Component
public class CatalogQueries {

    private final MongoTemplate mongo;

    public CatalogQueries(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    // Appends a review inside the product document in one atomic update, without reading it first.
    public boolean addReview(String productId, Product.Review review) {
        var result = mongo.updateFirst(
                Query.query(where("id").is(productId)),
                new Update().push("reviews", review),
                Product.class);
        return result.getMatchedCount() == 1;
    }

    // Number of products and average price per category, computed by the database.
    public List<CategoryStats> statsByCategory() {
        Aggregation pipeline = newAggregation(
                group("category").count().as("products").avg("pricePaise").as("averagePricePaise"),
                sort(Sort.Direction.ASC, "_id"));
        return mongo.aggregate(pipeline, Product.class, CategoryStats.class).getMappedResults();
    }

    public record CategoryStats(@Id String category, int products, double averagePricePaise) {
    }
}

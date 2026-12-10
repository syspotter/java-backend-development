package com.example.shop;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;
    private final CatalogQueries catalog;

    public ProductController(ProductRepository repository, CatalogQueries catalog) {
        this.repository = repository;
        this.catalog = catalog;
    }

    @GetMapping
    public List<Product> search(@RequestParam(required = false) String category,
                                @RequestParam(required = false) String tag,
                                @RequestParam(required = false) Long maxPrice) {
        if (category != null) {
            return repository.findByCategoryOrderByPricePaise(category);
        }
        if (tag != null) {
            return repository.findByTags(tag);
        }
        if (maxPrice != null) {
            return repository.findByPricePaiseLessThanEqualOrderByPricePaise(maxPrice);
        }
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable String id) {
        return repository.findById(id).orElseThrow(() -> notFound(id));
    }

    @GetMapping("/by-author")
    public List<Product> byAuthor(@RequestParam String name) {
        return repository.findByAuthor(name);
    }

    @GetMapping("/stats")
    public List<CatalogQueries.CategoryStats> stats() {
        return catalog.statsByCategory();
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody NewProduct request) {
        Product saved = repository.save(new Product(null, request.name(), request.category(),
                request.pricePaise(), request.tags(), request.attributes(), List.of()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.id()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<Void> addReview(@PathVariable String id, @RequestBody Product.Review review) {
        if (!catalog.addReview(id, review)) {
            throw notFound(id);
        }
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        if (!repository.existsById(id)) {
            throw notFound(id);
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private static ResponseStatusException notFound(String id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " does not exist");
    }

    record NewProduct(String name, String category, long pricePaise,
                      List<String> tags, Map<String, String> attributes) {
    }
}

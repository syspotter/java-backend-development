package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

// Checks the caching rules with an in-memory cache, so no Redis server is needed.
@SpringBootTest(properties = "spring.cache.type=simple")
class ProductServiceCachingTest {

    @Autowired
    ProductService products;

    @Autowired
    CacheManager cacheManager;

    @MockitoSpyBean
    ProductRepository repository;

    @BeforeEach
    void emptyTheCache() {
        cacheManager.getCache("products").clear();
    }

    @Test
    void secondReadComesFromTheCache() {
        products.get(1);
        products.get(1);

        verify(repository, times(1)).findById(1);
    }

    @Test
    void changePriceUpdatesTheCachedValue() {
        products.get(2);
        products.changePrice(2, 15_000);

        assertThat(products.get(2).pricePaise()).isEqualTo(15_000);
        verify(repository, times(2)).findById(2); // the first get, and inside changePrice
    }

    @Test
    void deleteRemovesTheCachedValue() {
        products.get(3);
        products.delete(3);

        assertThatThrownBy(() -> products.get(3)).isInstanceOf(ProductNotFoundException.class);
        verify(repository, times(2)).findById(3);
    }

    @Test
    void missingProductsAreNotCached() {
        assertThatThrownBy(() -> products.get(99)).isInstanceOf(ProductNotFoundException.class);
        assertThatThrownBy(() -> products.get(99)).isInstanceOf(ProductNotFoundException.class);

        verify(repository, times(2)).findById(99);
    }
}

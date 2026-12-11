package com.example.shop;

import java.util.Map;

public class Catalog {

    private final Map<String, Integer> prices;

    public Catalog(Map<String, Integer> prices) {
        this.prices = Map.copyOf(prices);
    }

    public int price(String sku) {
        Integer price = prices.get(sku);
        if (price == null) {
            throw new IllegalArgumentException("unknown product: " + sku);
        }
        return price;
    }
}

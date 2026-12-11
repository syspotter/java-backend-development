package com.example.shop;

import java.util.HashMap;
import java.util.Map;

public class Inventory {

    private final Map<String, Integer> stock;

    public Inventory(Map<String, Integer> stock) {
        this.stock = new HashMap<>(stock);
    }

    public synchronized int reserve(String sku, int quantity) {
        int left = stock.getOrDefault(sku, 0) - quantity;
        if (left < 0) {
            throw new IllegalStateException("not enough " + sku);
        }
        stock.put(sku, left);
        return left;
    }
}

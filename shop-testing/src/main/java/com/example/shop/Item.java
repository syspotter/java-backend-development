package com.example.shop;

public record Item(String sku, long unitPaise, int quantity) {

    public Item {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive: " + quantity);
        }
    }

    public long linePaise() {
        return unitPaise * quantity;
    }
}

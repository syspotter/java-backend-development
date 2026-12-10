package com.example.shop;

import java.util.List;

public class PriceCalculator {

    static final long BULK_THRESHOLD_PAISE = 100_000; // 1,000 rupees
    static final String WELCOME_COUPON = "WELCOME50";
    static final long WELCOME_DISCOUNT_PAISE = 5_000; // 50 rupees

    public long total(List<Item> items, String coupon) {
        long subtotal = items.stream().mapToLong(Item::linePaise).sum();
        long total = subtotal >= BULK_THRESHOLD_PAISE ? subtotal * 90 / 100 : subtotal;
        if (WELCOME_COUPON.equals(coupon)) {
            total -= WELCOME_DISCOUNT_PAISE;
        }
        return Math.max(total, 0);
    }
}

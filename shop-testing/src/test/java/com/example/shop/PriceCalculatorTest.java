package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("PriceCalculator")
class PriceCalculatorTest {

    private PriceCalculator calculator;

    @BeforeEach
    void createCalculator() {
        calculator = new PriceCalculator();
    }

    @Test
    @DisplayName("adds up quantity times unit price")
    void addsUpLines() {
        List<Item> items = List.of(new Item("PEN-7", 2_500, 4), new Item("NOTE-2", 12_000, 1));

        long total = calculator.total(items, null);

        assertEquals(22_000, total);
    }

    @ParameterizedTest(name = "subtotal {0} gives total {1}")
    @CsvSource({
            "99999, 99999",
            "100000, 90000",
            "250000, 225000"
    })
    @DisplayName("takes 10% off from 1,000 rupees")
    void bulkDiscount(long subtotal, long expectedTotal) {
        assertEquals(expectedTotal, calculator.total(List.of(new Item("BOOK-1", subtotal, 1)), null));
    }

    @Test
    @DisplayName("an empty order costs nothing, with or without a coupon")
    void emptyOrder() {
        assertAll(
                () -> assertEquals(0, calculator.total(List.of(), null)),
                () -> assertEquals(0, calculator.total(List.of(), "WELCOME50")));
    }

    @Test
    @DisplayName("an item needs a positive quantity")
    void rejectsZeroQuantity() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Item("PEN-7", 2_500, 0));

        assertEquals("quantity must be positive: 0", error.getMessage());
    }

    @Nested
    @DisplayName("with the WELCOME50 coupon")
    class WithCoupon {

        @Test
        @DisplayName("takes 50 rupees off")
        void takesFiftyRupeesOff() {
            assertEquals(7_000, calculator.total(List.of(new Item("NOTE-2", 12_000, 1)), "WELCOME50"));
        }

        @Test
        @DisplayName("applies after the bulk discount")
        void afterBulkDiscount() {
            assertEquals(85_000, calculator.total(List.of(new Item("BOOK-1", 100_000, 1)), "WELCOME50"));
        }

        @Test
        @DisplayName("never makes the total negative")
        void neverNegative() {
            assertEquals(0, calculator.total(List.of(new Item("PEN-7", 2_500, 1)), "WELCOME50"));
        }
    }
}

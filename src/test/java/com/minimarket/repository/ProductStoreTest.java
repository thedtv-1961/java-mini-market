package com.minimarket.repository;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.minimarket.model.Product;
import com.minimarket.model.Food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductStoreTest {
    @Test
    void addShouldRejectCodeThatDuplicatesAfterNormalization() {
        ProductStore store = new ProductStore();
        Product firstProduct = new Food(" f01 ", "Sữa tươi", 10, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        Product duplicateProduct = new Food("F01", "Sữa tươi khác", 5, new BigDecimal("15000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");

        assertTrue(store.add(firstProduct));
        assertFalse(store.add(duplicateProduct));
        assertEquals(1, store.getAll().size());
        assertEquals("F01", store.getAll().getFirst().getCode());
    }
}

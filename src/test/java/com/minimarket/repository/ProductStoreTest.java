package com.minimarket.repository;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.minimarket.model.Product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductStoreTest {
    @Test
    void addShouldRejectCodeThatDuplicatesAfterNormalization() {
        ProductStore store = new ProductStore();
        Product firstProduct = new Product(" f01 ", "Sữa tươi", 10, new BigDecimal("32000"));
        Product duplicateProduct = new Product("F01", "Sữa tươi khác", 5, new BigDecimal("15000"));

        assertTrue(store.add(firstProduct));
        assertFalse(store.add(duplicateProduct));
        assertEquals(1, store.toArray().length);
        assertEquals("F01", store.toArray()[0].getCode());
    }
}

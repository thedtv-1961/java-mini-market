package com.minimarket.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductCodesTest {
    @Test
    void normalizeShouldRejectNullCode() {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalize(null));
    }

    @Test
    void normalizeShouldRejectEmptyCode() {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalize(""));
    }

    @Test
    void normalizeShouldRejectCodeWithOnlyOneDigit() {
        assertThrows(IllegalArgumentException.class, () -> ProductCodes.normalize("F1"));
    }
}

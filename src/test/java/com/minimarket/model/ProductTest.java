package com.minimarket.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {
    @Test
    void inventoryValueShouldMultiplyUnitPriceByQuantity() {
        Product product = new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        // check xem công thức có cho ra kq đúng ko
        assertEquals(0, product.inventoryValue().compareTo(new BigDecimal("640000")));
    }

    @Test
    void restockShouldRejectNegativeAmountWithoutChangingProduct() {
        Product product = new Food("F02", "Sữa chua", 10, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");

        // giá trị âm ko pass đc check if
        assertThrows(IllegalArgumentException.class, () -> product.restock(-5));

        // update fail thì ko đc update qty + giá
        assertEquals(10, product.getQuantity());
        assertEquals(0, product.getUnitPrice().compareTo(new BigDecimal("32000")));
    }

    @Test
    void restockShouldRejectZeroAmountWithoutChangingProduct() {
        Product product = new Crockery("C01", "Ly sứ", 4, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 10, 1));

        // giá trị 0 ko pass đc check if
        assertThrows(IllegalArgumentException.class, () -> product.restock(0));

        assertEquals(4, product.getQuantity());
        assertEquals(0, product.getUnitPrice().compareTo(new BigDecimal("45000")));
    }
}

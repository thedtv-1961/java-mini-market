package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.model.Food;

import java.time.LocalDate;

public class Lab1_Q4_C_BigDecimalInventoryMultiple {
    public static void main(String[] args) {
        Product product = new Food("F01", "sp A", 3, new BigDecimal("12500.50"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");

        System.out.println(product.inventoryValue().toPlainString()); // 37501.50
    }
}

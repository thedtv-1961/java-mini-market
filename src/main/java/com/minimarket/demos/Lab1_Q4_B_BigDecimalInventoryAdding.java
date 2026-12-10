package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.model.Food;

import java.time.LocalDate;

public class Lab1_Q4_B_BigDecimalInventoryAdding {
    public static void main(String[] args) {
        Product[] products = {
                new Food("f01", "sp 1", 1, new BigDecimal("1000"), LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                new Food("f02", "sp 2", 1, new BigDecimal("2000"), LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                new Food("f03", "sp 3", 1, new BigDecimal("3000.00"), LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
        };

        BigDecimal result = totalInventoryValue(products);
        System.out.println(result); // 6000.00

        BigDecimal result2 = totalInventoryValue2(products);
        System.out.println(result2); // 0
    }

    private static BigDecimal totalInventoryValue(Product[] items) {
        BigDecimal total = BigDecimal.ZERO; // chính là gì trị 0 của BigDecimal cái này là constant

        for (Product item : items) {
            total = total.add(item.inventoryValue()); // phải gán total = giá trị mới
        }

        return total;
    }

    private static BigDecimal totalInventoryValue2(Product[] items) {
        BigDecimal total = BigDecimal.ZERO; // chính là gì trị 0 của BigDecimal cái này là constant

        for (Product item : items) {
            total.add(item.inventoryValue()); // không gán lại giá trị
        }

        return total;
    }
}

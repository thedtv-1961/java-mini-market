package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 5 - bài 5 - (b) thêm F03 Bánh quy giá 30.000 (trùng giá F01);
public class Lab5_Q5_B_AddProductDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Food("F03", "Bánh quy", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F")
        };

        for (Product product : products) {
            System.out.println(product.getCode() + " | " + product.getName() + " | "
                    + product.getUnitPrice().toPlainString());
        }
    }
}

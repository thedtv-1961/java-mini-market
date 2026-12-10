package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Product;
import com.minimarket.model.ProductType;

// (c) trong Main (hoặc method kiểm thử riêng) gọi 5 ca kiểm thử của mục 3.2 với ngày cố định 2026-10-12;
public class Lab2_Q5_C_EvalueteSaleDemo {
    public static void main(String[] args) {
        // ngày cố định 2026-10-12;
        LocalDate today = LocalDate.of(2026, 10, 12);

        Product electronics = new Product("E01", ProductType.ELECTRONICS, "Điện máy", 2, new BigDecimal("1000000"));
        test("ELECTRONICS: tồn 2", electronics, today, "bán được");

        Product expiredFood = new Product("F01", ProductType.FOOD, "Thực phẩm hết hạn", 5, new BigDecimal("30000"));
        expiredFood.setExpiryDate(LocalDate.of(2026, 10, 1));
        test("FOOD: tồn 5, hạn 2026-10-01", expiredFood, today, "khó bán");

        Product outOfStockFood = new Product("F02", ProductType.FOOD, "Thực phẩm hết hàng", 0, new BigDecimal("30000"));
        outOfStockFood.setExpiryDate(LocalDate.of(2026, 10, 1));
        test("FOOD: tồn 0, hạn 2026-10-01", outOfStockFood, today, "bình thường");

        Product oldCrockery = new Product("C01", ProductType.CROCKERY, "Sành sứ nhập lâu", 60, new BigDecimal("45000"));
        oldCrockery.setImportDate(LocalDate.of(2026, 9, 25));
        test("CROCKERY: tồn 60, nhập 2026-09-25", oldCrockery, today, "bán chậm");

        Product recentCrockery = new Product("C02", ProductType.CROCKERY, "Sành sứ nhập gần", 60,
                new BigDecimal("45000"));
        recentCrockery.setImportDate(LocalDate.of(2026, 10, 5));
        test("CROCKERY: tồn 60, nhập 2026-10-05", recentCrockery, today, "bình thường");
    }

    private static void test(String testName, Product product, LocalDate today, String expected) {
        String actual = Product.evaluateSales(product, today);
        System.out.println(testName + " | mong muốn: " + expected + " | thực tế: " + actual);
    }
}

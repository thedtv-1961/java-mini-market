package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;

// (c) trong Main (hoặc method kiểm thử riêng) gọi 5 ca kiểm thử của mục 3.2 với ngày cố định 2026-10-12;
public class Lab2_Q5_C_EvalueteSaleDemo {
    public static void main(String[] args) {
        // ngày cố định 2026-10-12;
        LocalDate today = LocalDate.of(2026, 10, 12);

        Product electronics = new Electronics("E01", "Điện máy", 2, new BigDecimal("1000000"),
                12, new BigDecimal("1.5"));
        test("ELECTRONICS: tồn 2", electronics, today, "bán được");

        Product expiredFood = new Food("F01", "Thực phẩm hết hạn", 5, new BigDecimal("30000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1), "Nhà cung cấp F");
        test("FOOD: tồn 5, hạn 2026-10-01", expiredFood, today, "khó bán");

        Product outOfStockFood = new Food("F02", "Thực phẩm hết hàng", 0, new BigDecimal("30000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 1), "Nhà cung cấp F");
        test("FOOD: tồn 0, hạn 2026-10-01", outOfStockFood, today, "bình thường");

        Product oldCrockery = new Crockery("C01", "Sành sứ nhập lâu", 60, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 9, 25));
        test("CROCKERY: tồn 60, nhập 2026-09-25", oldCrockery, today, "bán chậm");

        Product recentCrockery = new Crockery("C02", "Sành sứ nhập gần", 60,
                new BigDecimal("45000"), "Nhà sản xuất C", LocalDate.of(2026, 10, 5));
        test("CROCKERY: tồn 60, nhập 2026-10-05", recentCrockery, today, "bình thường");
    }

    private static void test(String testName, Product product, LocalDate today, String expected) {
        String actual = Product.evaluateSales(product, today);
        System.out.println(testName + " | mong muốn: " + expected + " | thực tế: " + actual);
    }
}

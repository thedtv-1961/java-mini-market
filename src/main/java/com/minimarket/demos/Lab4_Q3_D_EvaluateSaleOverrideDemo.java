package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 4 - bài 3 - với ngày 12/10/2026 và dữ liệu mẫu: F01 "khó bán", C01 "bán chậm", E01 "bán được"; dòng display() của F01 có thêm hạn dùng; bản đổi tên báo lỗi method does not override or implement a method from a supertype.
public class Lab4_Q3_D_EvaluateSaleOverrideDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);

        // food: nhập 01/09 x 12/10 = 41 ngày, tồn 12 -> khó bán
        Product food = new Food("F01", "Sữa tươi", 12, new BigDecimal("32000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 10), "Nhà cung cấp F");

        // Crockery: nhập 25/09 x 12/10 = 17 ngày, tồn 60 -> bán chậm
        Product crockery = new Crockery("C01", "Ly sứ", 60, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 9, 25));

        // electronics: tồn 2 -> bán đc
        Product electronics = new Electronics("E01", "Quạt điện", 2, new BigDecimal("1290000"),
                12, new BigDecimal("1.5"));

        test(food, today, "khó bán");
        test(crockery, today, "bán chậm");
        test(electronics, today, "bán được");

        System.out.println("\nThông tin chi tiết F01:");
        System.out.println(food.display());
    }

    private static void test(Product product, LocalDate today, String expected) {
        String actual = product.evaluateSale(today);
        System.out.println(product.getCode() + " | mong muốn: " + expected + " | thực tế: " + actual);
    }
}

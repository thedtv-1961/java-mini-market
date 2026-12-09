package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 4 - bài 4 - báo cáo in mỗi hàng một dòng cùng định dạng; bỏ nhánh case báo lỗi the switch expression does not cover all possible input values;
public class Lab4_Q4_D_Demo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                new Food("F01", "Sữa tươi", 12, new BigDecimal("32000"),
                        LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 20), "Nhà cung cấp A"),
                new Crockery("C01", "Bộ chén", 60, new BigDecimal("45000"),
                        "Nhà sản xuất A", LocalDate.of(2026, 10, 1)),
                new Electronics("E01", "Tủ lạnh", 2, new BigDecimal("1290000"),
                        24, new BigDecimal("1.5"))
        };

        System.out.println("Báo cáo sản phẩm (" + today + "):");
        for (Product product : products) {
            System.out.println(product.reportLine(today));
        }

        System.out.println();
        System.out.println("Mô tả bằng switch pattern:");
        for (Product product : products) {
            System.out.println(Product.describe(product));
        }
    }
}

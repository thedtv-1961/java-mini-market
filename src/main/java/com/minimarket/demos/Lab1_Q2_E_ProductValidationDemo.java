package com.minimarket.demos;

import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Lab1_Q2_E_ProductValidationDemo {
    public static void main(String[] args) {
        Product milk = new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        Product cup = new Crockery("C01", "ly sứ", 0, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 10, 1));
        Product fan = new Electronics("E01", "quạt điện", 7, new BigDecimal("1500000"),
                12, new BigDecimal("1.5"));

        System.out.println(milk);
        System.out.println(cup);
        System.out.println(fan);
        System.out.println("số sp = " + Product.getCreatedCount());
        System.out.println("-----------------");

        // số âm -> bị chặn lại do có điều kiện check if giá trị truyền vào
        test("Test 1", "F02", "sp A", -1, new BigDecimal("32000"));
        test("Test 2", "F02", "sp A", 20, new BigDecimal("-32000"));
        System.out.println("số sp = " + Product.getCreatedCount());

        // 0 -> bị chặn lại do có điều kiện check if giá trị truyền vào
        test("Test 3", "F02", "sp A", 20, new BigDecimal("0"));
        test("Test 4", "F02", "sp A", 0, new BigDecimal("32000"));
        System.out.println("số sp = " + Product.getCreatedCount());

        // code sai -> chỗ này phải đúng pattern ^[FCE][0-9]{2}$
        test("Test 5", "43", "sp A", 20, new BigDecimal("32000"));
        test("Test 6", "   f10   ", "sp B", 20, new BigDecimal("32000"));
        test("Test 7", "9f", "sp A", 20, new BigDecimal("32000"));
        System.out.println("số sp = " + Product.getCreatedCount());
    }

    private static void test(String testName, String code, String name, int qty, BigDecimal price) {
        try {
            new Food(code, name, qty, price, LocalDate.of(2026, 10, 1),
                    LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
            System.out.println(testName + ": pass");
        } catch (Exception e) {
            System.out.println(testName + ": " + e.getMessage());
        }
    }
}

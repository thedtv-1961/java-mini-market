package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;

import com.minimarket.comparator.PriceDescComparator;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 5 - bài 3 - kiểm chứng sắp xếp với fixture M2-collections.
public class Lab5_Q3_SortDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                        "Nhà sản xuất C", today.minusDays(20)),
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                        12, new BigDecimal("1.8"))
        };

        Product[] productsByCode = Arrays.copyOf(products, products.length);
        Arrays.sort(productsByCode);
        printAndCheck("Theo mã", productsByCode, new String[] { "C01", "E01", "E02", "F01", "F02" });

        Product[] productsByPrice = Arrays.copyOf(products, products.length);
        Arrays.sort(productsByPrice, new PriceDescComparator());
        printAndCheck("Theo giá giảm", productsByPrice, new String[] { "E01", "E02", "C01", "F01", "F02" });

        Product[] productsByQuantity = Arrays.copyOf(products, products.length);
        Arrays.sort(productsByQuantity, new Comparator<Product>() {
            @Override
            public int compare(Product left, Product right) {
                return Integer.compare(left.getQuantity(), right.getQuantity());
            }
        });
        printAndCheck("Theo tồn tăng", productsByQuantity, new String[] { "E01", "F02", "E02", "F01", "C01" });
    }

    private static void printAndCheck(String description, Product[] products, String[] expectedCodes) {
        System.out.println(description + ":");
        String[] actualCodes = new String[products.length];

        for (int i = 0; i < products.length; i++) {
            actualCodes[i] = products[i].getCode();
            System.out.println(actualCodes[i]);
        }

        if (!Arrays.equals(expectedCodes, actualCodes)) {
            throw new AssertionError(description + " mong muốn " + Arrays.toString(expectedCodes)
                    + " nhưng thực tế " + Arrays.toString(actualCodes));
        }

        System.out.println("ĐẠT: " + description);
    }
}

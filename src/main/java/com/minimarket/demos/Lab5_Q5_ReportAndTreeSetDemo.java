package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.TreeSet;

import com.minimarket.comparator.ReportProductComparator;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 5 - bài 5 - báo cáo in theo thứ tự C01 | E01, E02 | F01, F03, F02; TreeSet chỉ theo giá có size() = 5, sau khi thêm tiêu chí mã có size() = 6.
// phần giải thích xem Lab5_Q5_C_TreeSetComparatorDemo.java
public class Lab5_Q5_ReportAndTreeSetDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Food("F03", "Bánh quy", 10, new BigDecimal("30000"),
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

        Product[] productsForReport = Arrays.copyOf(products, products.length);
        Arrays.sort(productsForReport, new ReportProductComparator());
        printReportAndCheck(productsForReport,
                new String[] { "C01", "E01", "E02", "F01", "F03", "F02" });

        Comparator<Product> priceComparator = new Comparator<Product>() {
            @Override
            public int compare(Product left, Product right) {
                return left.getUnitPrice().compareTo(right.getUnitPrice());
            }
        };

        TreeSet<Product> productsByPrice = new TreeSet<>(priceComparator);
        productsByPrice.addAll(Arrays.asList(products));
        System.out.println("TreeSet chỉ theo giá, size(): " + productsByPrice.size());
        if (productsByPrice.size() != 5) {
            throw new AssertionError("TreeSet chỉ theo giá phải có size() = 5");
        }

        TreeSet<Product> productsByPriceAndCode = new TreeSet<>(
                priceComparator.thenComparing(Product::getCode));
        productsByPriceAndCode.addAll(Arrays.asList(products));
        System.out.println("TreeSet theo giá rồi mã, size(): " + productsByPriceAndCode.size());
        if (productsByPriceAndCode.size() != 6) {
            throw new AssertionError("TreeSet theo giá rồi mã phải có size() = 6");
        }
    }

    private static void printReportAndCheck(Product[] products, String[] expectedCodes) {
        System.out.println("Báo cáo theo loại, giá giảm dần, rồi mã:");
        String[] actualCodes = new String[products.length];

        for (int i = 0; i < products.length; i++) {
            actualCodes[i] = products[i].getCode();
            System.out.println(actualCodes[i]);
        }

        if (!Arrays.equals(expectedCodes, actualCodes)) {
            throw new AssertionError("Thứ tự báo cáo mong muốn " + Arrays.toString(expectedCodes)
                    + " nhưng thực tế " + Arrays.toString(actualCodes));
        }
    }
}

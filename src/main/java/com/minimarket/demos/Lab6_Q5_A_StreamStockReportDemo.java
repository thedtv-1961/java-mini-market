package com.minimarket.demos;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;

// Lab 6 - bài 5 - báo cáo thống kê tồn kho bằng Stream.
public class Lab6_Q5_A_StreamStockReportDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        List<Product> products = List.of(
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                        today.minusDays(10), today.minusDays(1), "Nhà cung cấp F"),
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                        "Nhà sản xuất C", today.minusDays(20)),
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                        12, new BigDecimal("1.8")));

        printStatistics(products, today);
    }

    private static void printStatistics(List<Product> products, LocalDate today) {
        Map<String, BigDecimal> inventoryValueByType = products.stream()
                .collect(Collectors.groupingBy(
                        product -> getTypeName(product.getType()), // key
                        TreeMap::new,
                        Collectors.reducing(BigDecimal.ZERO, Product::inventoryValue, BigDecimal::add))); // value

        Map<String, Long> productCountBySalesLevel = products.stream()
                .collect(Collectors.groupingBy(
                        product -> product.evaluateSale(today),
                        TreeMap::new,
                        Collectors.counting()));

        List<Product> topThreeProducts = products.stream()
                .sorted(Comparator.comparing(Product::inventoryValue).reversed()
                        .thenComparing(Product::getCode))
                .limit(3)
                .toList();

        BigDecimal totalVat = products.stream()
                .map(Product::vatAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println(inventoryValueByType);
        System.out.println(productCountBySalesLevel);
        System.out.println("top 3: " + topThreeProducts.stream()
                .map(Product::getCode)
                .collect(Collectors.joining(", ")));
        NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.US);
        System.out.println("tổng VAT " + numberFormat.format(totalVat));
    }

    private static String getTypeName(ProductType productType) {
        return switch (productType) {
            case FOOD -> "Food";
            case CROCKERY -> "Crockery";
            case ELECTRONICS -> "Electronics";
        };
    }
}

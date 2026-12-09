package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;

// Lab 6 - bài 3 - ba thứ tự sắp xếp giống hệt output Bài 5 (C01, E01, E02, F01, F02 / E01, E02, C01, F01, F02 / E01, F02, E02, F01, C01); bảng đếm in Crockery: 1, Electronics: 2, Food: 2; không còn lớp comparator riêng.
public class Lab6_Q3_C_CountProductsByTypeDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        List<Product> products = List.of(
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                        "Nhà sản xuất C", today.minusDays(20)),
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                        12, new BigDecimal("1.8")));

        // C01, E01, E02, F01, F02
        List<Product> productsByCode = new ArrayList<>(products);
        productsByCode.sort(Comparator.comparing(Product::getCode));
        printProductCodes("Theo mã", productsByCode);

        // giá desc
        // E01 E02 C01 F01 F02
        List<Product> productsByPrice = new ArrayList<>(products);
        productsByPrice.sort(Comparator.comparing(Product::getUnitPrice).reversed());
        printProductCodes("Theo giá giảm", productsByPrice);

        // qty asc
        // E01 F02 E02 F01 C01
        List<Product> productsByQuantity = new ArrayList<>(products);
        productsByQuantity.sort(Comparator.comparing(Product::getQuantity));
        printProductCodes("Theo tồn tăng", productsByQuantity);

        // TreeMap:
        // - tự sắp xếp theo key
        // - key unique
        // - nó sẽ sắp xếp theo dạng cây tree 
        Map<String, Integer> productCounts = new TreeMap<>();

        for (Product product : products) {
            String typeName = getTypeName(product.getType());
            int currentCount = productCounts.getOrDefault(typeName, 0);

            // gom theo type
            productCounts.put(typeName, currentCount + 1);
        }

        productCounts.forEach((typeName, count) -> System.out.println(typeName + ": " + count));
    }

    private static void printProductCodes(String description, List<Product> products) {
        System.out.println(description + ":");
        products.forEach(product -> System.out.println(product.getCode()));
    }

    private static String getTypeName(ProductType productType) {
        return switch (productType) {
            case FOOD -> "Food";
            case CROCKERY -> "Crockery";
            case ELECTRONICS -> "Electronics";
        };
    }
}

package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.utils.CollectionUtils;

// Lab 6 - bài 2 - (c)  sắp hết → F02, E01, E02; hết hạn → F02; điện máy sắp hết → E01, E02
public class Lab6_Q2_C_FilterProductsDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.now();
        List<Product> products = List.of(
                //
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"), today.minusDays(10), today,
                        "Nhà cung cấp F"),
                // sắp hết, hết hạn
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"), today.minusDays(10),
                        today.minusDays(1),
                        "Nhà cung cấp F"),
                //
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"), "Nhà sản xuất C",
                        today.minusDays(20)),
                // sắp hết
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"), 12,
                        new BigDecimal("1.5")),
                // sắp hết
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"), 12,
                        new BigDecimal("1.8")));

        // F02 E01 E02
        printProducts("Sắp hết", CollectionUtils.filter(products, CollectionUtils.lowStock));
        // F02
        printProducts("Hết hạn", CollectionUtils.filter(products, CollectionUtils.expired));
        // E01 E02
        printProducts("Điện máy sắp hết",
                CollectionUtils.filter(products, CollectionUtils.electronics.and(CollectionUtils.lowStock)));
    }

    private static void printProducts(String filterName, List<Product> products) {
        System.out.print(filterName + ": ");
        for (Product product : products) {
            System.out.print(product.getCode() + " ");
        }
        System.out.println();
    }
}

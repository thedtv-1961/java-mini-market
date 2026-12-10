package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.TreeSet;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 5 - bài 5 - (c) đưa 6 sản phẩm vào TreeSet với comparator chỉ theo giá, rồi với comparator có thêm thenComparing theo mã, in size() hai lần.
public class Lab5_Q5_C_TreeSetComparatorDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        // 6 items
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

        // logic sắp xếp theo giá
        Comparator<Product> priceComparator = new Comparator<Product>() {
            @Override
            public int compare(Product left, Product right) {
                return left.getUnitPrice().compareTo(right.getUnitPrice());
            }
        };

        // - TreeSet khá giống với Set<> cũng chỉ cho tồn tại unique nhưng lại phân biệt
        // theo tieu chí sắp xếp priceComparator chứ ko phải hasCode như bên Set
        // - TreeSet tự sắp xếp theo các phần tử đã định nghĩa ở priceComparator (logic
        // sắp xếp)
        // - gần giống với Set
        // chỉ có F01 ko có F03 vì bị unique phần giá 30000
        TreeSet<Product> productsByPrice = new TreeSet<>(priceComparator);
        productsByPrice.addAll(Arrays.asList(products));
        System.out.println("TreeSet chỉ theo giá, size(): " + productsByPrice.size());

        // thenComparing gần giống với query bên Laravel
        // F01 và F03 đều đc đưa vào list
        // key `F01_30000` khác `F03_30000`
        TreeSet<Product> productsByPriceAndCode = new TreeSet<>(
                priceComparator.thenComparing(Product::getCode));
        productsByPriceAndCode.addAll(Arrays.asList(products));
        System.out.println("TreeSet theo giá rồi mã, size(): " + productsByPriceAndCode.size());
    }
}

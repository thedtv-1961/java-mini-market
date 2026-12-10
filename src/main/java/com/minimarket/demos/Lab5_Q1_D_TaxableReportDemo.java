package com.minimarket.demos;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 4 - bài 5 - (d) minh họa kiểm tra VAT và báo cáo với fixture M2-collections.
public class Lab5_Q1_D_TaxableReportDemo {
    public static void main(String[] args) {
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                // (30000 * 10) * 0.05 = 15000
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                // (15000 * 5) * 0.05 = 3750
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                        today.minusDays(10), today.plusDays(10), "Nhà cung cấp F"),
                // (120000 * 60) * 0.10 = 720000
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                        "Nhà sản xuất C", today.minusDays(20)),
                // (1500000 * 2) * 0.10 = 300000
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                // (450000 * 8) * 0.10 = 360000
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                        12, new BigDecimal("1.8"))
                // 1398750
        };

        System.out.println("Báo cáo VAT M2-collections:");
        BigDecimal totalVat = BigDecimal.ZERO;
        NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.JAPAN);

        for (Product product : products) {
            BigDecimal vat = product.vatAmount();
            totalVat = totalVat.add(vat);
            System.out.println(product.getCode() + " = " + numberFormat.format(vat));
        }

        System.out.println("Tổng VAT: " + numberFormat.format(totalVat)); // 1,398,750
        test("Tổng VAT bằng 1398750", totalVat.compareTo(new BigDecimal("1398750")) == 0);

        // (12500.50 * 1) * 0.05 = 625.025 -> HALF_UP = 625
        Food fractionalPriceFood = new Food("F03", "Thực phẩm giá lẻ", 1, new BigDecimal("12500.50"),
                today.minusDays(1), today.plusDays(10), "Nhà cung cấp F");
        BigDecimal fractionalPriceVat = fractionalPriceFood.vatAmount();
        System.out.println("Food giá 12500.50, tồn 1 có VAT: " + fractionalPriceVat.toPlainString());
        test("VAT của Food bằng 625", fractionalPriceVat.compareTo(new BigDecimal("625")) == 0);
    }

    private static void test(String description, boolean passed) {
        if (!passed) {
            throw new AssertionError(description);
        }

        System.out.println("ĐẠT: " + description);
    }
}

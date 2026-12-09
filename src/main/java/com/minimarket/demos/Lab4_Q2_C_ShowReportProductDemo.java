package com.minimarket.demos;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.ProductStoreOld;

// Lab 4 - bài 2 - (c) viết báo cáo duyệt Product[] từ ProductStore.toArray(), in mã, loại, mức VAT, tiền VAT và tổng VAT, không dùng instanceof.
public class Lab4_Q2_C_ShowReportProductDemo {
    public static void main(String[] args) {
        ProductStoreOld productStore = new ProductStoreOld();

        // (32000 * 12) * 0.05 = 19200
        productStore.add(new Food("F01", "f 1", 12, new BigDecimal("32000"), LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 20), "nhà cung cấp A"));

        // (45000 * 60) * 0.10 = 270000
        productStore.add(
                new Crockery("C01", "c 1", 60, new BigDecimal("45000"), "nhà sản xuất A", LocalDate.of(2026, 10, 1)));
        
        
        // (1290000 * 2) * 0.10 = 258000
        productStore.add(new Electronics("E01", "e 1", 2, new BigDecimal("1290000"), 12, new BigDecimal("1.5")));

        printVatReport(productStore.toArray());
    }

    private static void printVatReport(Product[] products) {
        NumberFormat numberFormat = NumberFormat.getIntegerInstance(Locale.US);
        BigDecimal totalVat = BigDecimal.ZERO;

        // title
        System.out.printf("%-5s | %-12s | %8s | %12s%n", "Mã", "Loại", "Mức VAT", "Tiền VAT");

        for (Product product : products) {
            BigDecimal vatRatePercent = product.vatRate().multiply(new BigDecimal("100")); // lấy % của từng sp

            // 3 loại sp hiện tại tính chung 1 công thức = giá × SL × %
            BigDecimal vatAmount = product.vatAmount(); // tính VAT của sp này

            totalVat = totalVat.add(vatAmount);

            System.out.printf("%-5s | %-12s | %7s%% | %12s%n", product.getCode(), product.getType(),
                    vatRatePercent.toPlainString(), numberFormat.format(vatAmount));
        }

        System.out.println("Tổng VAT: " + numberFormat.format(totalVat));
    }
}

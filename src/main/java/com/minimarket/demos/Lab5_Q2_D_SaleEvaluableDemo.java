package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.SaleEvaluable;

// Lab 5 - bài 2 - (d) chạy với ngày đánh giá LocalDate.of(2026, 10, 12).
// - E01 → "bán được", F02 → "khó bán", C01 → "bán chậm", F01 và E02 → "bình thường"; đổi ngày đánh giá sang 2026-10-25 thì F01 chuyển thành "khó bán".
public class Lab5_Q2_D_SaleEvaluableDemo {
    public static void main(String[] args) {
        // 12/10
        LocalDate today = LocalDate.of(2026, 10, 12);
        Product[] products = {
                // food: hạn 20/10, tồn 10 -> bình thường | today 25/10, tồn 10 -> khó bán
                new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                        LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20),
                        "Nhà cung cấp F"),
                // food: hạn 10/10, tồn 5 -> khó bán | today 25/10, tồn 5 -> khó bán
                new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 10), "Nhà cung cấp F"),
                // Crockery: nhập 22/9 x 12/10 = 20, tồn 60 -> bán chậm | today 25/10, nhập 22/9
                // x 25/10 = 33 -> bán chậm
                new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                        "Nhà sản xuất C", LocalDate.of(2026, 9, 22)),
                // Electronics: tồn 2 -> bán được | today 25/10 -> bán được
                new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                // Electronics: tồn 8 -> bình thường | today 25/10 -> bình thường
                new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                        12, new BigDecimal("1.8"))
        };

        // SaleEvaluable -> Product -> Food, Crockery, Electronics
        // khởi tạo bằng cách này thì các object phía dưới nó cũng có thể gọi ra đc,
        // nhưng phải gán giá trị product, nếu ko gán thì sẽ là null
        SaleEvaluable[] saleEvaluables = new SaleEvaluable[products.length];

        for (int i = 0; i < products.length; i++) {
            saleEvaluables[i] = products[i];
        }

        System.out.println("Đánh giá mức bán ngày " + today + ":");
        reportSales(products, saleEvaluables, today);
        checkSales(products, saleEvaluables, today, new String[] {
                "bình thường", "khó bán", "bán chậm", "bán được", "bình thường"
        });

        // 25/10
        LocalDate laterDate = LocalDate.of(2026, 10, 25);
        System.out.println("\nĐánh giá mức bán ngày " + laterDate + ":");
        reportSales(products, saleEvaluables, laterDate);
        checkSales(products, saleEvaluables, laterDate, new String[] {
                "khó bán", "khó bán", "bán chậm", "bán được", "bình thường"
        });
    }

    private static void reportSales(Product[] products, SaleEvaluable[] saleEvaluables, LocalDate today) {
        for (int i = 0; i < saleEvaluables.length; i++) {
            System.out.println(products[i].getCode() + " → \"" + saleEvaluables[i].evaluateSale(today) + "\"");
        }
    }

    private static void checkSales(Product[] products, SaleEvaluable[] saleEvaluables, LocalDate today,
            String[] expectedSalesLevels) {
        for (int i = 0; i < saleEvaluables.length; i++) {
            String actualSalesLevel = saleEvaluables[i].evaluateSale(today);
            if (!expectedSalesLevels[i].equals(actualSalesLevel)) {
                throw new AssertionError(products[i].getCode() + " mong muốn '" + expectedSalesLevels[i]
                        + "' nhưng thực tế '" + actualSalesLevel + "'");
            }
        }
    }
}

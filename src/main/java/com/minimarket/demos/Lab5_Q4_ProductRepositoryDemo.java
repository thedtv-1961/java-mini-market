package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryProductRepository;
import com.minimarket.repository.ProductRepository;

// Lab 5 - bài 4 - (d) thêm 12 sản phẩm để kiểm tra mảng tự giãn, thêm lại một mã đã có.4
// - danh sách in đủ 12 hàng; thêm trùng mã in "Mã F01 đã tồn tại"; tìm trong thư mục src/main/java/com/minimarket/ui không có dòng nào chứa InMemoryProductRepository.
public class Lab5_Q4_ProductRepositoryDemo {
    public static void main(String[] args) {
        ProductRepository productRepository = new InMemoryProductRepository();
        LocalDate today = LocalDate.now();

        Product[] products = {
                new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                        today.minusDays(10), today.plusDays(10), "Vinamilk"),
                new Food("F02", "Sữa chua", 15, new BigDecimal("12000"),
                        today.minusDays(5), today.plusDays(15), "Vinamilk"),
                new Food("F03", "Bánh mì", 10, new BigDecimal("18000"),
                        today.minusDays(1), today.plusDays(3), "ABC Bakery"),
                new Food("F04", "Trứng gà", 30, new BigDecimal("3500"),
                        today.minusDays(2), today.plusDays(20), "Trang trại X"),
                new Crockery("C01", "Bát sứ", 0, new BigDecimal("45000"),
                        "Minh Long", today),
                new Crockery("C02", "Đĩa sứ", 12, new BigDecimal("55000"),
                        "Minh Long", today),
                new Crockery("C03", "Ly sứ", 25, new BigDecimal("30000"),
                        "Minh Long", today),
                new Crockery("C04", "Ấm trà", 8, new BigDecimal("125000"),
                        "Bát Tràng", today),
                new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")),
                new Electronics("E02", "Quạt điện", 5, new BigDecimal("850000"),
                        24, new BigDecimal("0.06")),
                new Electronics("E03", "Ấm siêu tốc", 2, new BigDecimal("350000"),
                        12, new BigDecimal("1.8")),
                new Electronics("E04", "Máy xay sinh tố", 4, new BigDecimal("720000"),
                        18, new BigDecimal("0.5"))
        };

        for (Product product : products) {
            productRepository.add(product);
        }

        Product duplicateProduct = new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                today.minusDays(10), today.plusDays(10), "Vinamilk");
        if (!productRepository.add(duplicateProduct)) {
            System.out.println("Mã F01 đã tồn tại");
        }

        System.out.println("Danh sách sản phẩm:");
        for (Product product : productRepository.getAll()) {
            System.out.println(product.toString(today));
        }
    }
}

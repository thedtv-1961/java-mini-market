package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryProductRepository;
import com.minimarket.repository.ProductRepository;

// Lab 6 - bài 1 - (c) nạp 5 hàng mẫu, xóa F02, thêm lại E01, tìm E99.
// - danh sách in F01, C01, E01, E02 đúng thứ tự nhập; thêm E01 in thông báo trùng mã; tìm E99 in "Không tìm thấy"; tìm kiếm Product[] trong src/main không còn kết quả.
public class Lab6_Q1_C_MapListDemo {
    public static void main(String[] args) {
        ProductRepository productRepository = new InMemoryProductRepository();
        LocalDate today = LocalDate.now();

        // taoj 5 products
        productRepository.add(new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                today.minusDays(2), today.plusDays(5), "Nhà cung cấp F"));
        productRepository.add(new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                today.minusDays(1), today.plusDays(7), "Nhà cung cấp F"));
        productRepository.add(new Crockery("C01", "Bát sứ", 60, new BigDecimal("120000"),
                "Nhà sản xuất C", today));
        productRepository.add(new Electronics("E01", "Nồi cơm điện", 2, new BigDecimal("1500000"),
                12, new BigDecimal("1.5")));
        productRepository.add(new Electronics("E02", "Ấm siêu tốc", 8, new BigDecimal("450000"),
                12, new BigDecimal("1.8")));

        System.out.println("Danh sách ban đầu:");
        printProducts(productRepository);

        // remove F02
        if (productRepository.remove("F02")) {
            System.out.println("Đã xóa F02.");
        }

        // ko thêm đc mã E01 vì trong xử lý có check duplicate `products.putIfAbsent`
        // trong repository
        Product duplicateProduct = new Electronics("E01", "Nồi cơm điện mới", 1,
                new BigDecimal("1600000"), 12, new BigDecimal("1.5"));
        if (productRepository.add(duplicateProduct)) {
            System.out.println("Đã thêm E01.");
        } else {
            System.out.println("Mã E01 đã tồn tại");
        }

        // tìm kiếm product ko tồn tại `E99`
        Product foundProduct = productRepository.findByCode("E99");
        if (foundProduct == null) {
        System.out.println("Không tìm thấy");
        } else {
        System.out.println(foundProduct);
        }

        System.out.println("Danh sách sau khi xóa F02:");
        printProducts(productRepository);
    }

    private static void printProducts(ProductRepository productRepository) {
        for (Product product : productRepository.getAll()) {
            System.out.println(product.getCode());
        }
    }
}

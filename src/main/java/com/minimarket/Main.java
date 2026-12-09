package com.minimarket;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.ProductStore;
import com.minimarket.repository.Repository;
import com.minimarket.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {

        // Product milk = new Product("f01", "Sữa tươi", 20, new BigDecimal("32000"));
        // Product crockery = new Product("C01", "Ly sứ", 0, new BigDecimal("45000"));
        // Product electronics = new Product("E01", "Quạt điện", 7, new
        // BigDecimal("1500000"));

        // Lab 1 - bài 5 - (c) dùng var cho các biến local trong Main ở chỗ kiểu đã hiển
        // nhiên;
        // var milk = new Product("f01", "Sữa tươi", 20, new BigDecimal("32000"));
        // var crockery = new Product("C01", "Ly sứ", 0, new BigDecimal("45000"));
        // var electronics = new Product("E01", "Quạt điện", 7, new
        // BigDecimal("1500000"));

        // System.out.println(milk);
        // System.out.println(crockery);
        // System.out.println(electronics);
        // System.out.println("Đã tạo " + Product.getCreatedCount() + " sản phẩm");

        // Lab 3 - bài 1 - (d)
        // lab3Bai1D();

        // Lab 2 - bài 1 - (d) Main gọi new MarketApp().run()
        // new MarketApp().run();

        // Lab 5 - bài 4 - (d) thêm 12 sản phẩm để kiểm tra mảng tự giãn, thêm lại một
        // mã đã có.
        // ProductRepository productRepository = new InMemoryProductRepository();

        // Lab 6 - bài 4 - (b) cho Product implements Identifiable; ConsoleMenu nhận
        // Repository<Product>, xóa ProductRepository cũ;
        Repository<Product> productRepository = new InMemoryRepository<>();
        loadSampleProducts(productRepository);
        new ConsoleMenu(productRepository).run();
    }

    private static void loadSampleProducts(Repository<Product> productRepository) {
        Product[] products = {
                // Lab 2 - bài 1 - (b) nạp sẵn 3 hàng mẫu: F01 Sữa tươi (tồn 20, 32000), C01 Bát
                // sứ (tồn 0, 45000), E01 Nồi cơm điện (tồn 7, 1500000);
                new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"), LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                new Crockery("C01", "Bát sứ", 0, new BigDecimal("45000"), "Nhà sản xuất C", LocalDate.of(2026, 10, 1)),
                new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"), 12, new BigDecimal("1.5"))
        };

        for (Product product : products) {
            productRepository.add(product);
        }
    }

    // Lab 4 - bài 1 - (d) Thêm một hàng mỗi loại vào ProductStore và thử dữ liệu
    // Electronics không hợp lệ.
    private static void lab3Bai1D() {
        ProductStore store = new ProductStore();
        LocalDate today = LocalDate.now();

        Product food = new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                today.minusDays(10), today.plusDays(10), "Vinamilk");
        if (store.add(food)) {
            System.out.println("Đã thêm " + food.getCode());
        }

        Crockery crockery = new Crockery("C01", "Ly sứ", 0, new BigDecimal("45000"),
                "Minh Long", today);
        crockery.validateImportDate(today);
        if (store.add(crockery)) {
            System.out.println("Đã thêm " + crockery.getCode());
        }

        Product electronics = new Electronics("E01", "Quạt điện", 7, new BigDecimal("1500000"),
                24, new BigDecimal("0.06"));
        if (store.add(electronics)) {
            System.out.println("Đã thêm " + electronics.getCode());
        }

        try {
            Electronics invalidElectronics = new Electronics("E02", "Nồi cơm điện", 3,
                    new BigDecimal("900000"), -1, new BigDecimal("0.7"));
            store.add(invalidElectronics);
        } catch (IllegalArgumentException e) {
            System.out.println("Không thể tạo điện máy không hợp lệ: " + e.getMessage());
        }

        System.out.println("Số hàng hợp lệ trong kho: " + store.getAll().size());
        store.printAll();
    }
}

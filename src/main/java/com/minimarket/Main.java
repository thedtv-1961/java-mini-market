package com.minimarket;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.repository.ProductStore;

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
        lab3Bai1D();

        // Lab 2 - bài 1 - (d) Main gọi new MarketApp().run()
        new MarketApp().run();
    }

    // Lab 3 - bài 1 - (d) Trong Main thêm F01, C01 rồi f01 vào kho mới, đối chiếu
    // còn 2 hàng. Phần tự giãn/xóa/sắp xếp mảng vẫn là mở rộng, không phải điều
    // kiện để có toArray.
    private static void lab3Bai1D() {
        ProductStore store = new ProductStore();

        Product food = new Product("F01", "Sữa tươi", 20, new BigDecimal("32000"));
        if (store.add(food)) {
            System.out.println("Đã thêm " + food.getCode());
        }

        Product crockery = new Product("C01", "Ly sứ", 0, new BigDecimal("45000"));
        if (store.add(crockery)) {
            System.out.println("Đã thêm " + crockery.getCode());
        }

        Product duplicate = new Product("f01", "Sữa tươi", 20, new BigDecimal("32000"));
        if (!store.add(duplicate)) {
            System.out.println("Mã đã tồn tại: " + duplicate.getCode());
        }

        System.out.println("Số hàng còn lại: " + store.toArray().length);
        store.printAll();
    }
}

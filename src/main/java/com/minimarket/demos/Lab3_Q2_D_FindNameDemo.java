package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.repository.ProductStore;

// Lab 3 - bài 2 - (d) minh họa tìm sản phẩm theo tên gần đúng.
public class Lab3_Q2_D_FindNameDemo {
    public static void main(String[] args) {
        ProductStore store = new ProductStore();

        store.add(new Product("F01", "Sữa tươi Vinamilk", 20, new BigDecimal("32000")));
        store.add(new Product("F02", "Sữa chua", 10, new BigDecimal("15000")));
        store.add(new Product("C01", "Ly sứ", 5, new BigDecimal("45000")));

        System.out.println("Danh sách sản phẩm:");
        store.printAll();

        String searchName = "SỮA";
        Product[] foundProducts = store.findByName(searchName);

        System.out.println("\nKết quả tìm theo tên \"" + searchName + "\":");
        if (foundProducts.length == 0) {
            System.out.println("Không tìm thấy sản phẩm.");
        } else {
            for (Product product : foundProducts) {
                System.out.println(product);
            }
        }
    }
}

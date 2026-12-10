package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.repository.ProductStoreOld;

import java.time.LocalDate;

public class Lab3_Q4_D_AddRemoveSortDemo {
    public static void main(String[] args) {
        ProductStoreOld store = new ProductStoreOld();
        String[] codes = { "F01", "E01", "C01", "F02", "C02", "E02", "F03", "C03", "E03", "F04" };

        for (String code : codes) {
            Product product;
            if (code.startsWith("F")) {
                product = new Food(code, "Sản phẩm " + code, 1, new BigDecimal("1000"),
                        LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
            } else if (code.startsWith("C")) {
                product = new Crockery(code, "Sản phẩm " + code, 1, new BigDecimal("1000"),
                        "Nhà sản xuất C", LocalDate.of(2026, 10, 1));
            } else {
                product = new Electronics(code, "Sản phẩm " + code, 1, new BigDecimal("1000"),
                        12, new BigDecimal("1.5"));
            }
            if (!store.add(product)) {
                System.out.println("Không thể thêm hàng " + code);
                return;
            }
        }

        System.out.println("all = " + codes.length + " sp");
        printCodes(store.toArray());

        if (!store.remove("C02")) {
            System.out.println("Không tìm thấy hàng C02 để xóa");
            return;
        }

        Product[] productsAfterRemove = store.toArray();
        System.out.println("sau khi xóa C02 (còn " + productsAfterRemove.length + " sp):");
        printCodes(productsAfterRemove);

        store.sortByCode();
        System.out.println("sau khi sắp xếp theo mã:");
        printCodes(store.toArray());
    }

    private static void printCodes(Product[] products) {
        for (Product product : products) {
            System.out.println(product.getCode());
        }
    }
}

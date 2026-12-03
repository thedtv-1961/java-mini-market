package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.repository.ProductStore;

public class Lab3_Q4_D_AddRemoveSortDemo {
    public static void main(String[] args) {
        ProductStore store = new ProductStore();
        String[] codes = { "F01", "E01", "C01", "F02", "C02", "E02", "F03", "C03", "E03", "F04" };

        for (String code : codes) {
            Product product = new Product(code, "Sản phẩm " + code, 1, new BigDecimal("1000"));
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

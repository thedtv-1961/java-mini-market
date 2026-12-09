package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Food;
import com.minimarket.repository.ProductStore;

// Lab 4 - bài 5 - (c) indexOf nhận String, chuẩn hóa mã trước khi so sánh, không cần tạo Product để tìm.
public class Lab4_Q5_C_ProductStoreIndexOfDemo {
    public static void main(String[] args) {
        ProductStore store = new ProductStore();
        store.add(new Food("F01", "Sữa tươi", 12, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 20), "Nhà cung cấp A"));

        String codeToFind = " f01 ";
        // -> vì trong indexOf đã xử lí nomalize rồi
        int index = store.indexOf(codeToFind);

        System.out.println("Tìm mã '" + codeToFind + "' tại vị trí: " + index);
    }
}

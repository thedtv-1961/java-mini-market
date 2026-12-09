package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;

// Lab 6 - bài 4 - (c) gọi repo.addAll(List<Food>) và thử thêm Electronics vào một Repository<Food>.
// - menu chạy như trước; addAll với 2 thực phẩm trả 2; dòng thêm Electronics vào Repository<Food> báo lỗi biên dịch "incompatible types" (sau đó comment lại).
public class Lab6_Q4_C_RepositoryGenericDemo {
    public static void main(String[] args) {
        // thêm T là <Food> để repository biết đây là repository của Food
        Repository<Food> foodRepository = new InMemoryRepository<>();
        LocalDate today = LocalDate.now();

        Food firstFood = new Food("F01", "Sữa tươi", 10, new BigDecimal("30000"),
                today.minusDays(2), today.plusDays(5), "Nhà cung cấp F");
        Food secondFood = new Food("F02", "Sữa chua", 5, new BigDecimal("15000"),
                today.minusDays(1), today.plusDays(7), "Nhà cung cấp F");

        int addedCount = foodRepository.addAll(List.of(firstFood, secondFood));
        System.out.println("Số thực phẩm đã thêm: " + addedCount);

        // Cái này không thêm được vì foodRepository có T hiện tại là <Food> ko phải
        // Electronics
        Electronics electronics = new Electronics("E01", "Nồi cơm điện", 2,
                new BigDecimal("1500000"), 12, new BigDecimal("1.5"));

        // Bỏ comment để xem lỗi biên dịch: incompatible types (Electronics không phải
        // Food).
        // foodRepository.add(electronics);
    }
}

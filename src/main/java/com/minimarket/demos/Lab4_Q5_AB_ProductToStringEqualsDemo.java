package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.model.Food;

// Lab 4 - bài 5 - (a), (b) toString in mã hàng; equals so sánh mã sau khi chuẩn hóa.
public class Lab4_Q5_AB_ProductToStringEqualsDemo {
    public static void main(String[] args) {
        Food p = new Food("F01", "Sữa tươi", 12, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 20), "Nhà cung cấp A");
        Food foodWithLowercaseCode = new Food("f01", "Sữa tươi", 12, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 12, 20), "Nhà cung cấp A");

        System.out.println(p);

        // -> true vì 2 object này tương tự nhau
        // cái code f01 trước khi được đưa vào object thì nó đã nomalize thành F01 nên
        // khi so sánh thì 2 object này = nhau
        System.out.println(foodWithLowercaseCode.equals(p));
    }
}

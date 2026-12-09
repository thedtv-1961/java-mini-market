package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Food;
import com.minimarket.model.Crockery;

import java.time.LocalDate;

public class Lab1_Q5_A_StaticAndInstanceBlock {
    public static void main(String[] args) {
        // static chỉ được gọi 1 lần duy nhất cho dù là gọi N lần
        // instance cứ khi nào new thì được gọi
        new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        new Crockery("C01", "ly sứ", 0, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 10, 1));

        // kết quả:
        // đây là static block
        // đây là instance block
        // đây là instance block
    }
}

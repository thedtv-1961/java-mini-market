package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;
import com.minimarket.model.Food;

import java.time.LocalDate;

public class Lab1_Q5_B_RecordClass {
    public static void main(String[] args) {
        Product p = new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        System.out.println(p.toSummary());
    }
}

package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;

public class Lab1_Q5_B_RecordClass {
    public static void main(String[] args) {
        Product p = new Product("F01", "Sữa tươi", 20, new BigDecimal("32000"));
        System.out.println(p.toSummary());
    }
}

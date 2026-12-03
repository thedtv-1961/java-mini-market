package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;

public class Lab1_Q5_A_StaticAndInstanceBlock {
    public static void main(String[] args) {
        // static chỉ được gọi 1 lần duy nhất cho dù là gọi N lần
        // instance cứ khi nào new thì được gọi
        Product milk = new Product("F01", "Sữa tươi", 20, new BigDecimal("32000"));
        Product cup = new Product("C01", "ly sứ", 0, new BigDecimal("45000"));

        // kết quả:
        // đây là static block
        // đây là instance block
        // đây là instance block
    }
}

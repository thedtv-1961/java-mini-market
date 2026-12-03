package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.model.Product;

public class Lab1_Q4_C_BigDecimalInventoryMultiple {
    public static void main(String[] args) {
        Product product = new Product("F01", "sp A", 3, new BigDecimal("12500.50"));

        System.out.println(product.inventoryValue().toPlainString()); // 37501.50
    }
}

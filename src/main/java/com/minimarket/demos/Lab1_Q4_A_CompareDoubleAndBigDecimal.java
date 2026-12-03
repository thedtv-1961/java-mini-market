package com.minimarket.demos;

import java.math.BigDecimal;

public class Lab1_Q4_A_CompareDoubleAndBigDecimal {
    public static void main(String[] args) {
        double doubleVal = 0.1 + 0.2;
        System.out.println(doubleVal);
        // kq: 0.30000000000000004 vì double chỉ lưu kết quả gần đúng kiểu
        // floating point và nó được biểu diễn bằng nhị phân nên khi lấy ra chỉ lấy được kết quả gần đúng

        BigDecimal decimalVal = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println(decimalVal);
        // kq: 0.3 vì BigDecimal có phân biệt phần nguyên và phần thập phân
    }
}

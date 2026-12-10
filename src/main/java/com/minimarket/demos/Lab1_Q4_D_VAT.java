package com.minimarket.demos;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Lab1_Q4_D_VAT {
    public static void main(String[] args) {
        BigDecimal vatRate = new BigDecimal("0.05"); // 5%
        BigDecimal taxableValue = new BigDecimal("10.10");

        // HALF_UP là làm tròn lên, VD: 1.5 -> 2, 1.7 -> 2, 1.4 -> 1
        // 0.505 -> vì HALF_UP lên nên 0.5 là 1
        BigDecimal vat1 = taxableValue.multiply(vatRate).setScale(0, RoundingMode.HALF_UP);
        BigDecimal vat2 = taxableValue.multiply(vatRate).setScale(0, RoundingMode.HALF_UP);

        BigDecimal totalVat = BigDecimal.ZERO; // là số 0 cái này là constant của BigDecimal
        totalVat = totalVat.add(vat1);
        totalVat = totalVat.add(vat2);

        System.out.println("VAT 1: " + vat1.toPlainString()); // 1
        System.out.println("VAT 2: " + vat2.toPlainString()); // 1
        System.out.println("Tổng VAT: " + totalVat.toPlainString()); // 2

        // Giải thích compareTo khác equals:
        // - compareTo: là so sánh giá trị số. -1 là bên trái nhỏ hơn, 0 là bằng nhau, 1
        // là bên phải lớn hơn
        // <bên trái>.compareTo(<bên phải>)
        // - equals: ko chỉ so sánh giá trị số mà còn so sánh cả phần thập phân sau dấu
        // xem DecimalCompareDemo.java
        // ví dụ:
        BigDecimal a = new BigDecimal("2.0");
        BigDecimal b = new BigDecimal("2.00");

        // 0: giá trị số bằng nhau, thực chất là nó đã bằng nhau
        System.out.println(a.compareTo(b));
        // false: tuy phần nguyên đã bằng nhau nhưng phần thập phân đang khác nhau nên kq là false
        System.out.println(a.equals(b));
    }
}

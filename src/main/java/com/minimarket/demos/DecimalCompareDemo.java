package com.minimarket.demos;

import java.math.BigDecimal;

public class DecimalCompareDemo {
    public static void main(String[] args) {
        BigDecimal a = new BigDecimal(32000);
        BigDecimal b = new BigDecimal(32000);
        BigDecimal c = new BigDecimal(32000.0);
        BigDecimal d = new BigDecimal(32000.5);
        BigDecimal e = new BigDecimal(32000.50);
        BigDecimal f = new BigDecimal("32000.0");
        BigDecimal g = new BigDecimal("32000.00");
        BigDecimal h = new BigDecimal(0);

        // so sánh mỗi số
        System.out.println(a.compareTo(b));
        System.out.println(a.compareTo(c));
        System.out.println(d.compareTo(e));
        System.out.println(f.compareTo(g));
        System.out.println(a.compareTo(BigDecimal.valueOf(0)));
        System.out.println(h.compareTo(BigDecimal.valueOf(0)));
        System.out.println(h.compareTo(BigDecimal.valueOf(0.0)));

        // so sánh cả số + số thập phân
        System.out.println(a.equals(b));
        System.out.println(a.equals(c));
        System.out.println(d.equals(e));
        System.out.println(f.equals(g));
        System.out.println(h.equals(BigDecimal.valueOf(0)));
        System.out.println(h.equals(BigDecimal.valueOf(0.0)));
    }
}

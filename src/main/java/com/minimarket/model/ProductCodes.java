package com.minimarket.model;

import java.math.BigDecimal;
import java.util.Locale;

public final class ProductCodes {
    public static final String PRODUCT_CODE_PATTERN = "^[FCE][0-9]{2}$";

    // Lab 3 - bài 2 - (a) Tách logic chuẩn hóa của Bài 1 vào ProductCodes.normalize
    // theo 2.4; constructor Product dùng helper này trước khi gán final code. Mã
    // hợp lệ là [FCE][0-9]{2}.
    public static final String normalize(String code) {
        if (code == null) {
            throw new IllegalArgumentException("code không được null");
        }

        // Locale.ROOT : ko phụ thuộc vào setting của máy
        String canonicalCode = code.strip().toUpperCase(Locale.ROOT);

        if (!canonicalCode.matches(ProductCodes.PRODUCT_CODE_PATTERN)) {
            throw new IllegalArgumentException("code không hợp lệ");
        }

        return canonicalCode;
    }

    // Lab 3 - bài 2 - (b) normalizeName gộp khoảng trắng. 
    public static final String normalizeName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("tên không được null");
        }

        // thay mỗi chuỗi gồm một hoặc nhiều ký tự khoảng trắng bằng một dấu cách
        return name.strip().replaceAll("\\s+", " ");
    }

    public static final void validateQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("số lượng phải >= 0");
        }
    }

    public static final void validateUnitPrice(BigDecimal unitPrice) {
        // xem DecimalCompareDemo
        if (unitPrice.equals(null) || unitPrice.compareTo(BigDecimal.valueOf(0)) <= 0) {
            throw new IllegalArgumentException("giá phải > 0");
        }
    }
}

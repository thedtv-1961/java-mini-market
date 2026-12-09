package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.minimarket.ConsoleDateFormats;

// Lab 4 - bài 1 - (b) tạo Food, Crockery, Electronics với trường riêng, constructor gọi super(...) và kiểm tra ràng buộc riêng;
public final class Crockery extends Product {
    private final String manufacturer;
    private LocalDate importDate;

    public Crockery(String code, String name, int quantity, BigDecimal unitPrice, String manufacturer,
            LocalDate importDate) {
        super(code, ProductType.CROCKERY, name, quantity, unitPrice);

        if (manufacturer == null || manufacturer.isBlank()) {
            throw new IllegalArgumentException("manufacturer không được để trống");
        }
        if (importDate == null) {
            throw new IllegalArgumentException("importDate không được null");
        }
        validateImportDate(importDate, LocalDate.now());

        this.manufacturer = manufacturer;
        this.importDate = importDate;
    }

    public void validateImportDate(LocalDate today) {
        validateImportDate(this.importDate, today);
    }

    private static void validateImportDate(LocalDate importDate, LocalDate today) {
        if (today == null) {
            throw new IllegalArgumentException("ngày kiểm tra không được null");
        }
        if (importDate == null || importDate.isAfter(today)) {
            throw new IllegalArgumentException("importDate không được sau hôm nay");
        }
    }

    // Lab 4 - bài 1 - (c) chuyển ba trường ngày từ Product về đúng lớp con;
    public LocalDate getImportDate() {
        return this.importDate;
    }

    public void setImportDate(LocalDate importDate) {
        validateImportDate(importDate, LocalDate.now());
        this.importDate = importDate;
    }

    public String getManufacturer() {
        return this.manufacturer;
    }

    // Lab 4 - bài 3 - (c) ghi đè display() ở mỗi lớp con, gọi super.display() rồi
    // nối thông tin riêng;
    @Override
    public String display() {
        String productDetails = super.display();
        productDetails += " | Nhà sản xuất: " + this.manufacturer
                + " | Ngày nhập kho: " + ConsoleDateFormats.format(this.importDate);
        return productDetails;
    }

    // Lab 4 - bài 4 - (b) đổi vatAmount() thành final và thêm reportLine(today) theo mẫu template method;
    @Override
    protected String reportSpecificDetails(LocalDate today) {
        return " | Nhà sản xuất: " + this.manufacturer + " | Ngày nhập kho: "
                + ConsoleDateFormats.format(this.importDate);
    }

    @Override
    public String evaluateSale(LocalDate today) {
        long daysInStock = ChronoUnit.DAYS.between(this.importDate, today);
        if (getQuantity() > 50 && daysInStock > 10) {
            return "bán chậm";
        }

        return "bình thường";
    }

    @Override
    public BigDecimal vatRate() {
        return new BigDecimal("0.10");
    }
}

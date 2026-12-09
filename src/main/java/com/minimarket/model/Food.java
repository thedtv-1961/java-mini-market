package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.ConsoleDateFormats;

// Lab 4 - bài 1 - (b) tạo Food, Crockery, Electronics với trường riêng, constructor gọi super(...) và kiểm tra ràng buộc riêng;
public final class Food extends Product {
    private LocalDate manufactureDate;
    private LocalDate expiryDate;
    private final String supplier;

    public Food(String code, String name, int quantity, BigDecimal unitPrice, LocalDate manufactureDate,
            LocalDate expiryDate, String supplier) {
        super(code, ProductType.FOOD, name, quantity, unitPrice);

        if (manufactureDate == null || expiryDate == null) {
            throw new IllegalArgumentException("manufactureDate và expiryDate không được null");
        }
        if (expiryDate.isBefore(manufactureDate)) {
            throw new IllegalArgumentException("expiryDate phải sau hoặc bằng ngày sản xuất");
        }
        if (supplier == null || supplier.isBlank()) {
            throw new IllegalArgumentException("supplier không được để trống");
        }

        this.manufactureDate = manufactureDate;
        this.expiryDate = expiryDate;
        this.supplier = supplier;
    }

    // Lab 4 - bài 1 - (c) chuyển ba trường ngày từ Product về đúng lớp con;
    public LocalDate getManufactureDate() {
        return this.manufactureDate;
    }

    public void setManufactureDate(LocalDate manufactureDate) {
        if (manufactureDate == null || this.expiryDate.isBefore(manufactureDate)) {
            throw new IllegalArgumentException("ngày sản xuất phải có và không sau hạn dùng");
        }
        this.manufactureDate = manufactureDate;
    }

    public LocalDate getExpiryDate() {
        return this.expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        if (expiryDate == null || expiryDate.isBefore(this.manufactureDate)) {
            throw new IllegalArgumentException("hạn dùng phải có và sau hoặc bằng ngày sản xuất");
        }
        this.expiryDate = expiryDate;
    }

    public String getSupplier() {
        return this.supplier;
    }

    // Lab 4 - bài 3 - (c) ghi đè display() ở mỗi lớp con, gọi super.display() rồi nối thông tin riêng;
    @Override
    public String display() {
        String productDetails = super.display();
        productDetails += " | Ngày sản xuất: " + ConsoleDateFormats.format(this.manufactureDate)
                + " | Hạn dùng: " + ConsoleDateFormats.format(this.expiryDate);

        if (this.expiryDate.isBefore(LocalDate.now())) {
            productDetails += " [HẾT HẠN]";
        }

        return productDetails;
    }

    // Lab 4 - bài 4 - (b) đổi vatAmount() thành final và thêm reportLine(today) theo mẫu template method;
    @Override
    protected String reportSpecificDetails(LocalDate today) {
        String productDetails = " | Ngày sản xuất: " + ConsoleDateFormats.format(this.manufactureDate)
                + " | Hạn dùng: " + ConsoleDateFormats.format(this.expiryDate);

        if (this.expiryDate.isBefore(today)) {
            productDetails += " [HẾT HẠN]";
        }

        return productDetails;
    }

    @Override
    public String evaluateSale(LocalDate today) {
        if (getQuantity() > 0 && this.expiryDate.isBefore(today)) {
            return "khó bán";
        }

        return "bình thường";
    }

    @Override
    public BigDecimal vatRate() {
        return new BigDecimal("0.05");
    }
}

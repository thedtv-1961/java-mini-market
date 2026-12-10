package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// Lab 4 - bài 1 - (b) tạo Food, Crockery, Electronics với trường riêng, constructor gọi super(...) và kiểm tra ràng buộc riêng;
public final class Electronics extends Product {
    private final int warrantyMonths;
    private final BigDecimal powerInKilowatts;

    public Electronics(String code, String name, int quantity, BigDecimal unitPrice, int warrantyMonths,
            BigDecimal powerInKilowatts) {
        super(code, ProductType.ELECTRONICS, name, quantity, unitPrice);

        if (warrantyMonths < 0) {
            throw new IllegalArgumentException("warrantyMonths phải >= 0");
        }
        if (powerInKilowatts == null || powerInKilowatts.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("powerInKilowatts phải >= 0");
        }

        this.warrantyMonths = warrantyMonths;
        this.powerInKilowatts = powerInKilowatts;
    }

    public int getWarrantyMonths() {
        return this.warrantyMonths;
    }

    public BigDecimal getPowerInKilowatts() {
        return this.powerInKilowatts;
    }

    // Lab 4 - bài 3 - (c) ghi đè display() ở mỗi lớp con, gọi super.display() rồi
    // nối thông tin riêng;
    @Override
    public String display() {
        String productDetails = super.display();
        productDetails += " | Bảo hành: " + this.warrantyMonths + " tháng"
                + " | Công suất: " + this.powerInKilowatts.toPlainString() + " kW";
        return productDetails;
    }

    // 4 - (b) đổi vatAmount() thành final và thêm reportLine(today)
    // theo mẫu template method;
    @Override
    protected String reportSpecificDetails(LocalDate today) {
        return " | Bảo hành: " + this.warrantyMonths + " tháng | Công suất: " + this.powerInKilowatts.toPlainString()
                + " kW";
    }

    @Override
    public String evaluateSale(LocalDate today) {
        if (getQuantity() < 3) {
            return "bán được";
        }

        return "bình thường";
    }

    @Override
    public BigDecimal vatRate() {
        return new BigDecimal("0.10");
    }
}

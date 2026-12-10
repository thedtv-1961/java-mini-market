package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.minimarket.ConsoleDateFormats;

public class Product {
    private final String code;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;
    private static int createdCount;
    // Lab 2 - bài 4 - (a) thêm field type vào Product
    private final ProductType type;
    // Lab 2 - bài 5 - (a) thêm field LocalDate expiryDate (thực phẩm) và LocalDate
    // importDate (sành sứ) vào Product, để null với loại không dùng;
    private LocalDate expiryDate;
    private LocalDate importDate;
    // Lab 3 - bài 3 - (a) thêm các field LocalDate vào model tạm của Bài 3.
    private LocalDate manufactureDate;

    public Product(String code, ProductType type, String name, int quantity, BigDecimal unitPrice) {
        String canonicalCode = ProductCodes.normalize(code);
        ProductCodes.validateQuantity(quantity);
        ProductCodes.validateUnitPrice(unitPrice);

        this.code = canonicalCode;
        this.type = type;
        this.name = name;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        createdCount++;
    }

    public Product(String code, String name, BigDecimal unitPrice) {
        // TODO: không tạo Product có giá 0
        this(code, name, 0, unitPrice);
        // TODO: chỉ tăng sau validate thành công?
        // createdCount++;
    }

    public Product(String code, String name, int quantity, BigDecimal unitPrice) {
        this(code, convertCodeToType(code), name, quantity, unitPrice);
    }

    public String getCode() {
        return this.code;
    }

    public ProductType getType() {
        return this.type;
    }

    public String getName() {
        return this.name;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public BigDecimal getUnitPrice() {
        return this.unitPrice;
    }

    public LocalDate getExpiryDate() {
        return this.expiryDate;
    }

    public LocalDate getImportDate() {
        return this.importDate;
    }

    public static int getCreatedCount() {
        return createdCount;
    }

    public LocalDate getManufactureDate() {
        return this.manufactureDate;
    }

    public void setManufactureDate(LocalDate manufactureDate) {
        this.manufactureDate = manufactureDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setQuantity(int quantity) {
        ProductCodes.validateQuantity(quantity);
        this.quantity = quantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        ProductCodes.validateUnitPrice(unitPrice);
        this.unitPrice = unitPrice;
    }

    public void setImportDate(LocalDate importDate) {
        this.importDate = importDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    // giá x số lượng
    public BigDecimal inventoryValue() {
        return this.unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public String toString() {
        return toString(LocalDate.now());
    }

    // Lab 3 - bài 3 - (d) khi in console dùng cùng dd/MM/uuuu và gắn nhãn [HẾT HẠN]
    // nếu hạn dùng trước ngày kiểm tra. RIÊNG CSV ở Bài 8 dùng chuẩn ISO
    // uuuu-MM-dd; parse/format qua LocalDate, không dùng chung formatter console để
    // đọc CSV.
    public String toString(LocalDate checkDate) {
        String productDetails = code + " | " + name + " | SL: " + quantity + " | Đơn giá: "
                + unitPrice.toPlainString() + " | Giá trị: " + inventoryValue().toPlainString();

        if (this.type == ProductType.FOOD) {
            productDetails += " | Ngày sản xuất: " + ConsoleDateFormats.format(this.manufactureDate)
                    + " | Hạn dùng: " + ConsoleDateFormats.format(this.expiryDate);

            if (this.expiryDate != null && this.expiryDate.isBefore(checkDate)) {
                productDetails += " [HẾT HẠN]";
            }
        } else if (this.type == ProductType.CROCKERY) {
            productDetails += " | Ngày nhập kho: " + ConsoleDateFormats.format(this.importDate);
        }

        return productDetails;
    }

    public void restock(int amount) {
        restock(amount, this.unitPrice);
    }

    // update lại số lượng và giá
    public void restock(int amount, BigDecimal newUnitPrice) {
        if (amount <= 0) {
            throw new IllegalArgumentException("số lượng phải > 0");
        }

        ProductCodes.validateUnitPrice(newUnitPrice);

        int updatedQuantity = 0;

        try {
            updatedQuantity = Math.addExact(quantity, amount);
        } catch (Exception e) {
            throw new IllegalArgumentException("số lượng bị tràn");
        }

        quantity = updatedQuantity;
        unitPrice = newUnitPrice;
    }

    // Lab 1 - bài 5 - (a) thêm static block và instance block có System.out.println
    // vào Product, tạo 2 object và quan sát log;
    // static {
    // System.out.println("đây là static block");
    // }

    // {
    // System.out.println("đây là instance block");
    // }

    // Lab 1 - bài 5 - (b) tạo record ProductSummary(String code, String name,
    // BigDecimal value) và method toSummary() trong Product;
    public ProductSummary toSummary() {
        return new ProductSummary(code, name, inventoryValue());
    }

    // Lab 2 - bài 4 - (b) viết vatRate(ProductType) bằng switch expression, không
    // dùng default
    public static BigDecimal vatRate(ProductType type) {
        return switch (type) {
            case FOOD -> new BigDecimal("0.05");
            case CROCKERY -> new BigDecimal("0.10");
            case ELECTRONICS -> new BigDecimal("0.10");
        };
    }

    // dựa vào code để convert ra loại type cúa sp
    private static ProductType convertCodeToType(String code) {
        String canonicalCode = ProductCodes.normalize(code);
        char key = canonicalCode.charAt(0);

        return switch (key) {
            case 'F' -> ProductType.FOOD;
            case 'C' -> ProductType.CROCKERY;
            case 'E' -> ProductType.ELECTRONICS;
            default -> throw new IllegalArgumentException("code không hợp lệ");
        };
    }

    // Lab 2 - bài 4 - (c) thêm chức năng 5 "Báo cáo VAT"
    public BigDecimal vatAmount() {
        return inventoryValue().multiply(vatRate(this.type)).setScale(0, RoundingMode.HALF_UP);
    }

    // Lab 2 - bài 5 - (b) viết evaluateSales(Product p, LocalDate today)
    // ELECTRONICS tồn < 3 → "bán được"
    // FOOD còn hàng và đã hết hạn → "khó bán"
    // CROCKERY tồn > 50 và lưu kho > 10 ngày → "bán chậm"
    public static String evaluateSales(Product product, LocalDate today) {
        switch (product.getType()) {
            case ELECTRONICS -> {
                if (product.getQuantity() < 3) {
                    return "bán được";
                }
            }
            case FOOD -> {
                LocalDate expiryDate = product.getExpiryDate();
                if (product.getQuantity() > 0 && expiryDate != null && expiryDate.isBefore(today)) {
                    return "khó bán";
                }
            }
            case CROCKERY -> {
                LocalDate importDate = product.getImportDate();
                if (product.getQuantity() > 50 && importDate != null) {
                    long daysInStock = ChronoUnit.DAYS.between(importDate, today);
                    if (daysInStock > 10) {
                        return "bán chậm";
                    }
                }
            }
        }
        return "bình thường";
    }
}

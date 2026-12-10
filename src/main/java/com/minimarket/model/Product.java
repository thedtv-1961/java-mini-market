package com.minimarket.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

import com.minimarket.ConsoleDateFormats;
import com.minimarket.repository.Identifiable;

// Lab 4 - bài 1 - (a) đổi Product thành abstract, giữ mã (final), tên, số lượng, đơn giá và constructor protected kiểm tra số lượng ≥ 0;
// Lab 4 - bài 4 - (a) khai báo Product là abstract sealed ... permits Food, Crockery, Electronics, ba lớp con là final;
// - sealed là chỉ cho phép các class đc liệt kê mới đc extend từ class này
// - lớp con cũng ko đc cho class khác extend -> có thể dùng final để chặn
// Lab 5 - bài 2 - (b) cài đặt quy tắc cho từng loại: điện máy tồn < 3, thực phẩm còn hàng và hết hạn, sành sứ tồn > 50 và lưu kho > 10 ngày; 
// Lab 5 - bài 3 - (a) cho Product cài đặt Comparable<Product> so sánh theo mã;
// Lab 6 - bài 4 - (b) cho Product implements Identifiable; ConsoleMenu nhận Repository<Product>, xóa ProductRepository cũ;
public abstract sealed class Product implements Taxable, SaleEvaluable, Comparable<Product>, Identifiable permits Food, Crockery, Electronics {
    private final String code;
    private String name;
    private int quantity;
    private BigDecimal unitPrice;
    private static int createdCount;
    // Lab 2 - bài 4 - (a) thêm field type vào Product
    private final ProductType type;

    protected Product(String code, ProductType type, String name, int quantity, BigDecimal unitPrice) {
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

    protected Product(String code, String name, BigDecimal unitPrice) {
        // TODO: không tạo Product có giá 0
        this(code, name, 0, unitPrice);
        // TODO: chỉ tăng sau validate thành công?
        // createdCount++;
    }

    protected Product(String code, String name, int quantity, BigDecimal unitPrice) {
        this(code, convertCodeToType(code), name, quantity, unitPrice);
    }

    public String getCode() {
        return this.code;
    }

    // Lab 6 - bài 4 - (b) cho Product implements Identifiable; ConsoleMenu nhận Repository<Product>, xóa ProductRepository cũ;
    @Override
    public String getId() {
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

    public static int getCreatedCount() {
        return createdCount;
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

    // giá x số lượng
    public BigDecimal inventoryValue() {
        return this.unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    @Override
    public BigDecimal taxableValue() {
        return inventoryValue();
    }

    // Lab 4 - bài 3 - (c) ghi đè display() ở mỗi lớp con, gọi super.display() rồi
    // nối thông tin riêng;
    public String display() {
        return code + " | " + name + " | SL: " + quantity + " | Đơn giá: "
                + unitPrice.toPlainString() + " | Giá trị: " + inventoryValue().toPlainString();
    }

    // Lab 4 - bài 4 - (b) đổi vatAmount() thành final và thêm reportLine(today)
    // theo mẫu template method;
    public final String reportLine(LocalDate today) {
        String productDetails = code + " | " + name + " | SL: " + quantity + " | Đơn giá: "
                + unitPrice.toPlainString() + " | Giá trị: " + inventoryValue().toPlainString();
        return productDetails + reportSpecificDetails(today);
    }

    protected abstract String reportSpecificDetails(LocalDate today);

    // Lab 4 - bài 5 - (a) toString trả Food[F01].
    @Override
    public final String toString() {
        return getClass().getSimpleName() + "[" + code + "]";
    }

    // Lab 4 - bài 5 - (b) equals/hashCode so cùng mã đã chuẩn hóa; nên final để lớp
    // con không thay quy tắc.
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Product product)) {
            return false;
        }

        return code.equals(product.code);
    }

    // Lab 4 - bài 5 - (b) equals/hashCode so cùng mã đã chuẩn hóa; nên final để lớp
    // con không thay quy tắc.
    @Override
    public final int hashCode() {
        return Objects.hash(code);
    }

    // Lab 5 - bài 3 - (a) cho Product cài đặt Comparable<Product> so sánh theo mã;
    // nếu class đã implement Comparable<Product> thì phải implement func này
    // func này quy định cách sắp xếp các product
    // <trái>.compareTo(<phải>)
    // - âm: trái nhỏ hơn
    // - 0: bằng nhau
    // - dương: trải lớn hơn
    @Override
    public int compareTo(Product other) {
        return this.code.compareTo(other.code);
    }

    // Lab 3 - bài 3 - (d) khi in console dùng cùng dd/MM/uuuu và gắn nhãn [HẾT HẠN]
    // nếu hạn dùng trước ngày kiểm tra. RIÊNG CSV ở Bài 8 dùng chuẩn ISO
    // uuuu-MM-dd; parse/format qua LocalDate, không dùng chung formatter console để
    // đọc CSV.
    public String toString(LocalDate checkDate) {
        String productDetails = code + " | " + name + " | SL: " + quantity + " | Đơn giá: "
                + unitPrice.toPlainString() + " | Giá trị: " + inventoryValue().toPlainString();

        if (this.type == ProductType.FOOD) {
            Food food = (Food) this;
            productDetails += " | Ngày sản xuất: " + ConsoleDateFormats.format(food.getManufactureDate())
                    + " | Hạn dùng: " + ConsoleDateFormats.format(food.getExpiryDate());

            if (food.getExpiryDate().isBefore(checkDate)) {
                productDetails += " [HẾT HẠN]";
            }
        } else if (this.type == ProductType.CROCKERY) {
            Crockery crockery = (Crockery) this;
            productDetails += " | Ngày nhập kho: " + ConsoleDateFormats.format(crockery.getImportDate());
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

    // Lab 4 - bài 2 - (a) khai báo abstract BigDecimal vatRate() trong Product và
    // cài đặt 5% / 10% / 10% ở ba lớp con;
    public abstract BigDecimal vatRate();

    // Lab 4 - bài 3 - (a) khai báo abstract String evaluateSale(LocalDate today)
    // trong Product;
    // Lab 5 - bài 2 - (b) cài đặt quy tắc cho từng loại: điện máy tồn < 3, thực
    // phẩm còn hàng và hết hạn, sành sứ tồn > 50 và lưu kho > 10 ngày;
    // chỗ này bỏ `@Override` cũng đc nhưng nên gữi lại để khi compile nó là
    // function từ interface SaleEvaluable
    @Override
    public abstract String evaluateSale(LocalDate today);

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

    // // Lab 2 - bài 4 - (c) thêm chức năng 5 "Báo cáo VAT"
    // // VAT: là bán hết hàng tồn thì thu đc bao nhiêu
    // public final BigDecimal vatAmount() {
    // return inventoryValue().multiply(vatRate()).setScale(0,
    // RoundingMode.HALF_UP);
    // }

    // Lab 4 - bài 4 - (c) viết describe(Product) bằng switch pattern có nhánh when
    // cho điện máy bảo hành ≥ 24 tháng;
    public static String describe(Product product) {
        LocalDate today = LocalDate.now();

        // Lab 4 - bài 4 - (d) thử bỏ một nhánh case và thử tạo lớp Toy extends Product.
        // -> Nếu bỏ đi 1 case lệnh switch sẽ báo lỗi, vì các class sealed từ class này
        // bị thiếu
        // -> có thể dùng switch-case cho các class extend từ class này
        // -> IDE có thể nhận biết đc có đang cover đủ case hay ko

        return switch (product) {
            case Food food -> "Thực phẩm: " + food.reportLine(today);
            case Crockery crockery -> "Sành sứ: " + crockery.reportLine(today);
            case Electronics electronics when electronics.getWarrantyMonths() >= 24 ->
                "Điện máy (bảo hành từ 24 tháng): " + electronics.reportLine(today);
            case Electronics electronics -> "Điện máy: " + electronics.reportLine(today);
        };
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
                Food food = (Food) product;
                LocalDate expiryDate = food.getExpiryDate();
                if (product.getQuantity() > 0 && expiryDate.isBefore(today)) {
                    return "khó bán";
                }
            }
            case CROCKERY -> {
                Crockery crockery = (Crockery) product;
                LocalDate importDate = crockery.getImportDate();
                if (product.getQuantity() > 50) {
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

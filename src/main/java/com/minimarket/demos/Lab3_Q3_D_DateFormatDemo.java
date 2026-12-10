package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import com.minimarket.ConsoleDateFormats;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;

// Lab 3 - bài 3 - (d) khi in console dùng cùng dd/MM/uuuu và gắn nhãn [HẾT HẠN] nếu hạn dùng trước ngày kiểm tra. RIÊNG CSV ở Bài 8 dùng chuẩn ISO uuuu-MM-dd; parse/format qua LocalDate, không dùng chung formatter console để đọc CSV.
public class Lab3_Q3_D_DateFormatDemo {
    public static void main(String[] args) {
        showInvalidDate();
        rejectExpiryBeforeManufactureDate();
        showExpiredProduct();
    }

    // case ngày ko hợp lệ
    private static void showInvalidDate() {
        String input = "31/02/2026"; // sai ngày

        try {
            LocalDate.parse(input, ConsoleDateFormats.CONSOLE_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            System.out.println("ngày không hợp lệ: " + input);
        }
    }

    // case thử hàm so sánh isBefore
    private static void rejectExpiryBeforeManufactureDate() {
        LocalDate manufactureDate = LocalDate.parse("01/09/2026", ConsoleDateFormats.CONSOLE_DATE_FORMATTER);
        LocalDate expiryDate = LocalDate.parse("01/08/2026", ConsoleDateFormats.CONSOLE_DATE_FORMATTER);

        if (expiryDate.isBefore(manufactureDate)) {
            System.out.println("hạn dùng " + ConsoleDateFormats.format(expiryDate)
                    + ", ngày sản xuất " + ConsoleDateFormats.format(manufactureDate));
            return;
        }

        System.out.println("ngày sản xuất và hạn dùng hợp lệ");
    }

    // in ngày theo format
    private static void showExpiredProduct() {
        Product product = new Product("F01", ProductType.FOOD, "sp hết hạn", 5, new BigDecimal("30000"));
        product.setManufactureDate(LocalDate.of(2026, 8, 1));
        product.setExpiryDate(LocalDate.of(2026, 9, 1));

        LocalDate checkDate = LocalDate.of(2026, 10, 12);
        System.out.println(product.toString(checkDate));
    }
}

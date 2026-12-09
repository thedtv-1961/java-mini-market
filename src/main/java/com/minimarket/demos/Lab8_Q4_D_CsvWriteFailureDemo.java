package com.minimarket.demos;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import com.minimarket.exception.InvalidProductException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Food;

// Lab 8 - bài 4 - (d) Giả lập lỗi ghi hoặc di chuyển file, kiểm tra file đích cũ còn nguyên. 
public class Lab8_Q4_D_CsvWriteFailureDemo {
    private static final Path CSV_FILE = Path.of("data/csv-3-existing.csv");
    private static final String OLD_FILE_CONTENT = "Nội dung CSV cũ cần được giữ nguyên";

    public static void main(String[] args) throws IOException {
        Files.writeString(CSV_FILE, OLD_FILE_CONTENT, StandardCharsets.UTF_8);

        Food invalidFood = new Food("F02", "Sữa,tươi", 2, new BigDecimal("10000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");

        boolean exportFailed = false;
        try {
            CsvFiles.exportProducts(CSV_FILE, List.of(invalidFood));
        } catch (InvalidProductException e) {
            exportFailed = true;
            System.out.println("Đã giả lập lỗi trong lúc ghi dữ liệu CSV: " + e.getMessage());
        }

        if (!exportFailed) {
            throw new IllegalStateException("Dữ liệu CSV không hợp lệ nhưng export không thất bại");
        }

        String currentFileContent = Files.readString(CSV_FILE, StandardCharsets.UTF_8);
        if (!OLD_FILE_CONTENT.equals(currentFileContent)) {
            throw new IllegalStateException("File CSV đích cũ đã bị thay đổi sau lỗi export");
        }

        Files.deleteIfExists(CSV_FILE);
        System.out.println("File đích cũ còn nguyên sau lỗi ghi.");
    }
}

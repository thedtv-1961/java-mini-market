package com.minimarket.demos;

import java.nio.file.Path;

import com.minimarket.exception.InvalidProductException;
import com.minimarket.io.CsvFiles;
import com.minimarket.io.CsvFiles.ImportError;
import com.minimarket.io.CsvFiles.InspectionResult;

// Lab 8 - bài 5 - (b), (c) xem exception chaining và suppressed exception.
// Lab 8 - bài 5 - (c) làm demo 2 AutoCloseable ném lỗi khi close để quan sát suppressed. Không in stack trace trong menu thông thường.
// - chế độ debug in được Caused by: java.time.format.DateTimeParseException cho dòng ngày sai; demo in đúng thứ tự Đóng B trước Đóng A và 2 dòng suppressed:.
public class Lab8_Q5_C_ExceptionChainingAndSuppressedDemo {
    private static final Path CSV_FILE = Path.of("data/csv-3-partial.csv");

    public static void main(String[] args) {
        showCsvCause();
        showSuppressedExceptions();
    }

    private static void showCsvCause() {
        InspectionResult inspection = CsvFiles.inspectProducts(CSV_FILE);
        ImportError firstError = inspection.errors().get(0);

        System.out.println("Stack trace dòng CSV lỗi đầu tiên:");
        InvalidProductException exception = new InvalidProductException(firstError.message(), firstError.cause());
        exception.printStackTrace(System.out);
    }

    private static void showSuppressedExceptions() {
        System.out.println("Demo đóng tài nguyên:");

        try (DemoResource resourceA = new DemoResource("A");
                DemoResource resourceB = new DemoResource("B")) {
            // cố tình tạo lỗi để xem hiển thị exception
            throw new Exception("Lỗi trong thân try");
        } catch (Exception e) {
            e.printStackTrace(System.out);
        }
    }

    private static class DemoResource implements AutoCloseable {
        private final String name;

        public DemoResource(String name) {
            this.name = name;
        }

        @Override
        public void close() throws Exception {
            System.out.println("Đóng " + name);
            // cố tình tạo lỗi để xem hiển thị exception
            throw new Exception("Lỗi khi đóng " + name);
        }
    }
}

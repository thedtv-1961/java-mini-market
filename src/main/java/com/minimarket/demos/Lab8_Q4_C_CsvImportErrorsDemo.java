package com.minimarket.demos;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.minimarket.exception.InvalidProductException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;

// Lab 8 - bài 4 - (c) Test header sai, thiếu cột cuối, mã trùng sau chuẩn hóa, ngày sai, giá âm, field chứa dấu phẩy/nháy kép bị từ chối, file thiếu; kho cũ không đổi.
public class Lab8_Q4_C_CsvImportErrorsDemo {
    private static final String HEADER = "type,code,name,quantity,unitPrice,extra1,extra2,extra3";
    private static final Path ERROR_FILE = Path.of("data/csv-3-error-case.csv");
    private static final Path MISSING_FILE = Path.of("data/csv-3-missing.csv");

    public static void main(String[] args) throws IOException {
        Repository<Product> productRepository = new InMemoryRepository<>();
        List<Product> originalProducts = createOriginalProducts();
        for (Product product : originalProducts) {
            productRepository.add(product);
        }

        try {
            checkImportFailure(HEADER + "\nFOOD,F02,Sữa tươi,2,10000,2026-10-01,2026-10-20",
                    "thiếu cột cuối", productRepository, originalProducts);
            checkImportFailure("type,code,name,quantity,unitPrice,extra1,extra2,extra3-sai\n"
                    + foodRow("F02", "Sữa tươi", "10000", "2026-10-01", "2026-10-20", "Nhà cung cấp F"),
                    "header sai", productRepository, originalProducts);
            checkImportFailure(HEADER + "\n"
                    + foodRow("F02", "Sữa tươi", "10000", "2026-10-01", "2026-10-20", "Nhà cung cấp F")
                    + "\n"
                    + foodRow(" f02 ", "Sữa khác", "11000", "2026-10-01", "2026-10-20", "Nhà cung cấp F"),
                    "mã trùng sau chuẩn hóa", productRepository, originalProducts);
            checkImportFailure(HEADER + "\n"
                    + foodRow("F02", "Sữa tươi", "10000", "ngày-sai", "2026-10-20", "Nhà cung cấp F"),
                    "ngày sai", productRepository, originalProducts);
            checkImportFailure(HEADER + "\n"
                    + foodRow("F02", "Sữa tươi", "-10000", "2026-10-01", "2026-10-20", "Nhà cung cấp F"),
                    "giá âm", productRepository, originalProducts);
            checkImportFailure(HEADER + "\nFOOD,F02,Sữa,tươi,2,10000,2026-10-01,2026-10-20,NCC",
                    "dấu phẩy trong field", productRepository, originalProducts);
            checkImportFailure(HEADER + "\nFOOD,F02,\"Sữa tươi\",2,10000,2026-10-01,2026-10-20,NCC",
                    "dấu nháy kép trong field", productRepository, originalProducts);

            checkExportFailure(new Food("F02", "Sữa,tươi", 2, new BigDecimal("10000"),
                    LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                    "dấu phẩy khi export");
            checkExportFailure(new Food("F02", "Sữa \"tươi\"", 2, new BigDecimal("10000"),
                    LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                    "dấu nháy kép khi export");

            Files.deleteIfExists(MISSING_FILE);
            checkImportFailure(MISSING_FILE, "file không tồn tại", productRepository, originalProducts);
        } finally {
            Files.deleteIfExists(ERROR_FILE);
            Files.deleteIfExists(MISSING_FILE);
        }

        System.out.println("Các trường hợp CSV lỗi đều bị từ chối; kho cũ không thay đổi.");
    }

    private static List<Product> createOriginalProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Food("F01", "Sữa ban đầu", 10, new BigDecimal("32000"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp cũ"));
        products.add(new Crockery("C01", "Bát ban đầu", 5, new BigDecimal("45000"),
                "Nhà sản xuất cũ", LocalDate.of(2026, 10, 1)));
        products.add(new Electronics("E01", "Nồi ban đầu", 3, new BigDecimal("1500000"),
                12, new BigDecimal("1.5")));
        return products;
    }

    private static String foodRow(String code, String name, String price,
            String manufactureDate, String expiryDate, String supplier) {
        return "FOOD," + code + "," + name + ",2," + price + "," + manufactureDate + ","
                + expiryDate + "," + supplier;
    }

    private static void checkImportFailure(String csvContent, String testName,
            Repository<Product> productRepository, List<Product> originalProducts) throws IOException {
        Files.writeString(ERROR_FILE, csvContent, StandardCharsets.UTF_8);
        checkImportFailure(ERROR_FILE, testName, productRepository, originalProducts);
    }

    private static void checkImportFailure(Path file, String testName,
            Repository<Product> productRepository, List<Product> originalProducts) {
        boolean importFailed = false;
        try {
            CsvFiles.importProducts(file, productRepository);
        } catch (InvalidProductException e) {
            importFailed = true;
        }

        if (!importFailed) {
            throw new IllegalStateException("CSV lỗi không bị từ chối: " + testName);
        }

        checkStoreUnchanged(productRepository, originalProducts, testName);
        System.out.println("Đã từ chối: " + testName);
    }

    private static void checkExportFailure(Product product, String testName) {
        boolean exportFailed = false;
        try {
            CsvFiles.exportProducts(ERROR_FILE, List.of(product));
        } catch (InvalidProductException e) {
            exportFailed = true;
        }

        if (!exportFailed) {
            throw new IllegalStateException("Field không hợp lệ khi export nhưng không bị từ chối: " + testName);
        }

        System.out.println("Đã từ chối: " + testName);
    }

    private static void checkStoreUnchanged(Repository<Product> productRepository,
            List<Product> originalProducts, String testName) {
        List<Product> currentProducts = productRepository.getAll();
        if (currentProducts.size() != originalProducts.size()) {
            throw new IllegalStateException("Kho đã thay đổi sau lỗi " + testName);
        }

        for (int index = 0; index < originalProducts.size(); index++) {
            if (currentProducts.get(index) != originalProducts.get(index)) {
                throw new IllegalStateException("Kho đã thay đổi sau lỗi " + testName);
            }
        }
    }
}

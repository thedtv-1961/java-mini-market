package com.minimarket.demos;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import com.minimarket.io.CsvFiles;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;

// Lab 8 - bài 4 - (b) Fixture CSV-3 của tài liệu 0, ngày 2026-10-12; test xuất rồi nhập vào kho mới, so từng field cả type/giá/ngày/nhà cung cấp/bảo hành/công suất. 
public class Lab8_Q4_B_CsvRoundTripDemo {
    private static final LocalDate TEST_DATE = LocalDate.of(2026, 10, 12);

    public static void main(String[] args) {
        List<Product> expectedProducts = createCsv3Products();
        Repository<Product> importedRepository = new InMemoryRepository<>();

        CsvFiles.exportProducts(Path.of("data/csv-3.csv"), expectedProducts);
        CsvFiles.importProducts(Path.of("data/csv-3.csv"), importedRepository);

        List<Product> importedProducts = importedRepository.getAll();
        if (expectedProducts.size() != importedProducts.size()) {
            throw new IllegalStateException("Số sản phẩm sau khi nhập không khớp");
        }

        for (int index = 0; index < expectedProducts.size(); index++) {
            compareProduct(expectedProducts.get(index), importedProducts.get(index));
        }

        System.out.println("Round-trip CSV-3 thành công với ngày kiểm thử " + TEST_DATE);
    }

    private static List<Product> createCsv3Products() {
        return List.of(
                new Food("F01", "Sữa tươi", 20, new BigDecimal("32000"),
                        LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F"),
                new Crockery("C01", "Bát sứ", 0, new BigDecimal("45000"),
                        "Nhà sản xuất C", TEST_DATE),
                new Electronics("E01", "Nồi cơm điện", 7, new BigDecimal("1500000"),
                        12, new BigDecimal("1.5")));
    }

    private static void compareProduct(Product expected, Product actual) {
        compare(expected.getType() == actual.getType(), "type", expected.getCode());
        compare(expected.getCode().equals(actual.getCode()), "code", expected.getCode());
        compare(expected.getName().equals(actual.getName()), "name", expected.getCode());
        compare(expected.getQuantity() == actual.getQuantity(), "quantity", expected.getCode());
        compare(expected.getUnitPrice().compareTo(actual.getUnitPrice()) == 0,
                "unitPrice", expected.getCode());

        if (expected instanceof Food expectedFood && actual instanceof Food actualFood) {
            compare(expectedFood.getManufactureDate().equals(actualFood.getManufactureDate()),
                    "manufactureDate", expected.getCode());
            compare(expectedFood.getExpiryDate().equals(actualFood.getExpiryDate()),
                    "expiryDate", expected.getCode());
            compare(expectedFood.getSupplier().equals(actualFood.getSupplier()),
                    "supplier", expected.getCode());
        } else if (expected instanceof Crockery expectedCrockery && actual instanceof Crockery actualCrockery) {
            compare(expectedCrockery.getManufacturer().equals(actualCrockery.getManufacturer()),
                    "manufacturer", expected.getCode());
            compare(expectedCrockery.getImportDate().equals(actualCrockery.getImportDate()),
                    "importDate", expected.getCode());
        } else if (expected instanceof Electronics expectedElectronics
                && actual instanceof Electronics actualElectronics) {
            compare(expectedElectronics.getWarrantyMonths() == actualElectronics.getWarrantyMonths(),
                    "warrantyMonths", expected.getCode());
            compare(expectedElectronics.getPowerInKilowatts().compareTo(actualElectronics.getPowerInKilowatts()) == 0,
                    "powerInKilowatts", expected.getCode());
        } else {
            throw new IllegalStateException("Loại sản phẩm sau khi nhập không khớp: " + expected.getCode());
        }
    }

    private static void compare(boolean isEqual, String fieldName, String productCode) {
        if (!isEqual) {
            throw new IllegalStateException("Field " + fieldName + " không khớp cho " + productCode);
        }
    }
}

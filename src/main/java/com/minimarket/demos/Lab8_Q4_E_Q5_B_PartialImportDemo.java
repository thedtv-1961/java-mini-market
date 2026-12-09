package com.minimarket.demos;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Scanner;

import com.minimarket.io.CsvFiles;
import com.minimarket.io.CsvFiles.ImportError;
import com.minimarket.io.CsvFiles.InspectionResult;
import com.minimarket.model.Electronics;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;

// Lab 8 - bài 4 - (e) xem trước 10 dòng CSV, sau đó mới chọn có nhập phần hợp lệ hay không.
// Lab 8 - bài 5 - (b) với kết quả inspectProducts, debug bằng errors().get(0).cause().printStackTrace(); 
public class Lab8_Q4_E_Q5_B_PartialImportDemo {
    private static final Path CSV_FILE = Path.of("data/csv-3-partial.csv");

    public static void main(String[] args) {
        Repository<Product> productRepository = new InMemoryRepository<>();
        Product originalProduct = new Electronics(
                "E01", "Hàng đang có trong kho", 2, new BigDecimal("500000"), 12, new BigDecimal("1.0"));
        productRepository.add(originalProduct);

        InspectionResult inspection = CsvFiles.inspectProducts(CSV_FILE);
        System.out.println("Sản phẩm hợp lệ: " + inspection.accepted().size());
        System.out.println("Dòng lỗi: " + inspection.errors().size());
        // Lab 8 - bài 5 - (a) Dùng parser 8 cột parseProductLine, giữ cause cho lỗi
        // parse và lỗi invariant của constructor;
        System.out.println("Stack trace nguyên nhân của dòng lỗi đầu tiên:");
        inspection.errors().get(0).cause().printStackTrace();

        for (ImportError error : inspection.errors()) {
            System.out.println("Dòng " + error.lineNumber() + ": " + error.message());
            System.out.println("  Nguyên nhân: " + error.cause().getMessage());
        }

        if (inspection.accepted().size() != 7 || inspection.errors().size() != 3) {
            throw new IllegalStateException("Fixture phải có 7 dòng hợp lệ và 3 dòng lỗi");
        }

        Scanner scanner = new Scanner(System.in);
        System.out.print("Nhập 7 sản phẩm hợp lệ vào kho? (y/n): ");
        String answer = scanner.nextLine().strip();

        if (answer.equalsIgnoreCase("y")) {
            productRepository.replaceAllValidated(inspection.accepted());
            if (productRepository.size() != 7) {
                throw new IllegalStateException("Kho chưa nhận đủ 7 sản phẩm hợp lệ");
            }
            System.out.println("Đã nhập " + productRepository.size() + " sản phẩm hợp lệ.");
        } else {
            if (productRepository.size() != 1 || productRepository.findById("E01") != originalProduct) {
                throw new IllegalStateException("Kho đã thay đổi dù người dùng chọn không nhập");
            }
            System.out.println("Không nhập dữ liệu; kho cũ được giữ nguyên.");
        }
    }
}

package com.minimarket.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import com.minimarket.repository.Repository;

// Lab 7 - bài 4 - (b) Chụp một DTO snapshot bất biến cho cả 3 báo cáo dưới inventoryLock, sau đó cho 3 Callable tính/xuất ở ngoài khóa; không truyền live Product cho từng worker. 
// Lab 7 - bài 4 - (c) invokeAll chạy task đồng thời nhưng vẫn chặn luồng gọi trong lúc chờ; có thể giữ menu chờ ở lab này hoặc thêm điều phối bất đồng bộ riêng. 
public class ParallelStockReports {
    private final Repository<Product> productRepository;

    public ParallelStockReports(Repository<Product> productRepository) {
        this.productRepository = productRepository;
    }

    public void printReports() throws InterruptedException {
        // list report theo ngày, ngày -> list product
        ReportSnapshot snapshot = this.createSnapshot();

        // Callable: là vừa chứa đc fnc trong đó mà fnc phải trả về value
        List<Callable<String>> reportTasks = new ArrayList<>();
        reportTasks.add(() -> this.createInventoryReport(snapshot));
        reportTasks.add(() -> this.createVatReport(snapshot));
        reportTasks.add(() -> this.createSalesReport(snapshot));

        // tạo 1 Executor có chứa 3 threads và chạy được cả 3 threads cùng lúc
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            System.out.println("Đang tạo 3 báo cáo, vui lòng chờ...");

            // Future giống như Promise, dùng .get() để lấy ra kết quả
            // invokeAll gửi các Callable chạy và chờ tất cả hoàn tất.
            // Vì menu gọi printReports trực tiếp nên menu cũng chờ tại đây.
            List<Future<String>> reportResults = executor.invokeAll(reportTasks);

            for (Future<String> reportResult : reportResults) {
                try {
                    System.out.print(reportResult.get());
                } catch (ExecutionException e) {
                    System.err.println("Không thể tạo một báo cáo: " + e.getCause());
                }
            }
        } finally {
            executor.shutdown();
        }
    }

    // tạo list report theo ngày, ngày -> list product
    private ReportSnapshot createSnapshot() {
        List<ProductSnapshot> products = new ArrayList<>();
        LocalDate today;

        synchronized (this.productRepository) {
            today = LocalDate.now();
            for (Product product : this.productRepository.getAll()) {
                products.add(new ProductSnapshot(product.getCode(), product.getName(), product.getType(),
                        product.getQuantity(), product.inventoryValue(), product.vatAmount(),
                        product.evaluateSale(today)));
            }
        }

        return new ReportSnapshot(today, products);
    }

    private String createInventoryReport(ReportSnapshot snapshot) {
        int totalQuantity = 0;
        int foodQuantity = 0;
        int crockeryQuantity = 0;
        int electronicsQuantity = 0;
        BigDecimal foodValue = BigDecimal.ZERO;
        BigDecimal crockeryValue = BigDecimal.ZERO;
        BigDecimal electronicsValue = BigDecimal.ZERO;

        for (ProductSnapshot product : snapshot.products()) {
            totalQuantity += product.quantity();

            switch (product.type()) {
                case FOOD -> {
                    foodQuantity += product.quantity();
                    foodValue = foodValue.add(product.inventoryValue());
                }
                case CROCKERY -> {
                    crockeryQuantity += product.quantity();
                    crockeryValue = crockeryValue.add(product.inventoryValue());
                }
                case ELECTRONICS -> {
                    electronicsQuantity += product.quantity();
                    electronicsValue = electronicsValue.add(product.inventoryValue());
                }
            }
        }

        return "Báo cáo tồn kho (" + snapshot.today() + "):\n"
                + "Tổng số lượng: " + totalQuantity + "\n"
                + "Thực phẩm: " + foodQuantity + " sản phẩm, giá trị " + foodValue.toPlainString() + "\n"
                + "Sành sứ: " + crockeryQuantity + " sản phẩm, giá trị " + crockeryValue.toPlainString() + "\n"
                + "Điện máy: " + electronicsQuantity + " sản phẩm, giá trị " + electronicsValue.toPlainString() + "\n";
    }

    private String createVatReport(ReportSnapshot snapshot) {
        BigDecimal foodVat = BigDecimal.ZERO;
        BigDecimal crockeryVat = BigDecimal.ZERO;
        BigDecimal electronicsVat = BigDecimal.ZERO;

        for (ProductSnapshot product : snapshot.products()) {
            switch (product.type()) {
                case FOOD -> foodVat = foodVat.add(product.vatAmount());
                case CROCKERY -> crockeryVat = crockeryVat.add(product.vatAmount());
                case ELECTRONICS -> electronicsVat = electronicsVat.add(product.vatAmount());
            }
        }

        return "Báo cáo VAT:\n"
                + "VAT thực phẩm: " + foodVat.toPlainString() + "\n"
                + "VAT sành sứ: " + crockeryVat.toPlainString() + "\n"
                + "VAT điện máy: " + electronicsVat.toPlainString() + "\n";
    }

    private String createSalesReport(ReportSnapshot snapshot) {
        StringBuilder report = new StringBuilder("Báo cáo mức bán (" + snapshot.today() + "):\n");

        for (ProductSnapshot product : snapshot.products()) {
            report.append(product.code()).append(" | ").append(product.name())
                    .append(" | Mức bán: ").append(product.salesLevel()).append("\n");
        }

        return report.toString();
    }

    private record ReportSnapshot(LocalDate today, List<ProductSnapshot> products) {
        private ReportSnapshot {
            products = List.copyOf(products);
        }
    }

    private record ProductSnapshot(String code, String name, ProductType type, int quantity,
            BigDecimal inventoryValue, BigDecimal vatAmount, String salesLevel) {
    }
}

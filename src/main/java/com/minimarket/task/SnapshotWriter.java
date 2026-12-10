package com.minimarket.task;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import com.minimarket.exception.InvalidProductException;
import com.minimarket.io.CsvFiles;
import com.minimarket.model.Product;
import com.minimarket.repository.Repository;

// Lab 7 - bài 1 - (a) Hoàn thiện khóa dữ liệu và SnapshotWriter ở 3.2; task gọi writer.saveSnapshot, không duyệt trực tiếp repository từ luồng nền. 
public class SnapshotWriter {
    private final Repository<Product> productRepository;
    private final Path file;

    public SnapshotWriter(Repository<Product> productRepository, Path file) {
        this.productRepository = Objects.requireNonNull(productRepository, "productRepository không được null");
        this.file = Objects.requireNonNull(file, "file không được null");
    }

    public void saveSnapshot() throws IOException {
        List<Product> products;

        // synchronized tại 1 thời điểm chi đc phép 1 thread được chạy
        // lock cái productRepository lại nếu thead khác muốn chạy phải chờ để đoạn code
        // này chạy xong đã
        // giống permistic lock
        synchronized (this.productRepository) {
            products = this.productRepository.getAll();
            try {
                CsvFiles.exportProducts(this.file, products);
            } catch (InvalidProductException e) {
                if (e.getCause() instanceof IOException ioException) {
                    throw ioException;
                }
                throw new IOException("Không thể ghi snapshot: " + this.file, e);
            }
        }
    }
}

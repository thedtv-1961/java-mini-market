package com.minimarket.demos;

import java.math.BigDecimal;

import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Electronics;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;

// Lab 8 - bài 3 - xuất 5 đơn vị khi tồn 3 thì console in thông báo lỗi rồi in [menu] hoàn tất thao tác cập nhật, tồn kho vẫn là 3; cập nhật hợp lệ cũng in dòng finally.
public class Lab8_Q3_A_QuantityUpdateFinallyDemo {
    public static void main(String[] args) {
        Repository<Product> productRepository = new InMemoryRepository<>();
        Product product = new Electronics("E01", "Quạt điện", 3, new BigDecimal("1500000"),
                12, new BigDecimal("1.5"));
        productRepository.add(product);

        ProductService productService = new ProductService(productRepository);

        System.out.println("Thử xuất 5 đơn vị khi tồn kho là 3:");
        updateQuantity(productService, product.getCode(), -5);
        System.out.println("Số lượng tồn sau thao tác lỗi: " + product.getQuantity());

        if (product.getQuantity() != 3) {
            throw new IllegalStateException("Tồn kho đã thay đổi sau thao tác bị từ chối.");
        }

        System.out.println("Thử cập nhật hợp lệ:");
        updateQuantity(productService, product.getCode(), 2);
        System.out.println("Số lượng tồn sau cập nhật hợp lệ: " + product.getQuantity());
    }

    private static void updateQuantity(ProductService productService, String code, int delta) {
        try {
            productService.updateQuantity(code, delta);
            System.out.println("Đã cập nhật số lượng tồn cho " + code + ".");
        } catch (MiniMarketException e) {
            System.out.println("Không thể cập nhật số lượng tồn: " + e.getMessage());
        } finally {
            System.out.println("[menu] hoàn tất thao tác cập nhật");
        }
    }
}

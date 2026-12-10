package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.repository.InMemoryRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;

// Lab 8 - bài 2 - kiểm tra lỗi mã trùng, dữ liệu thực phẩm sai và số hàng trong kho.
public class Lab8_Q2_A_ProductExceptionDemo {
    public static void main(String[] args) {
        Repository<Product> productRepository = new InMemoryRepository<>();
        ProductService productService = new ProductService(productRepository);

        addFood(productService, "F01", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 1));
        addFood(productService, "F01", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 1));
        addFood(productService, "F02", LocalDate.of(2026, 2, 1), LocalDate.of(2026, 1, 1));

        if (productRepository.size() != 1) {
            throw new IllegalStateException("Số hàng trong kho đã thay đổi sau thao tác bị từ chối.");
        }

        System.out.println("Số hàng trong kho: " + productRepository.size());
        System.out.println("Kho không đổi sau hai lần thêm lỗi.");
    }

    private static void addFood(ProductService productService, String code,
            LocalDate manufactureDate, LocalDate expiryDate) {
        try {
            Food food;

            try {
                food = new Food(code, "Sữa tươi", 10, new BigDecimal("32000"),
                        manufactureDate, expiryDate, "Nhà cung cấp");
            } catch (IllegalArgumentException e) {
                throw new InvalidProductException("Dữ liệu thực phẩm không hợp lệ", e);
            }

            productService.add(food);
            System.out.println("Đã thêm hàng " + code + ".");
        } catch (DuplicateCodeException e) {
            System.out.println("Lỗi: " + e.getMessage());
        } catch (MiniMarketException e) {
            System.out.println("Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }
}

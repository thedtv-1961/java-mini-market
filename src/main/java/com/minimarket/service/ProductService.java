package com.minimarket.service;

import java.util.Objects;

import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.repository.Repository;

// Lab 8 - bài 2 - (b) trong ProductService.add ném lỗi khi mã trùng, số lượng âm, hạn dùng trước ngày sản xuất;
public class ProductService {
    private final Repository<Product> productRepository;

    // true: đang rảnh, false: ko sửa đc 
    private boolean acceptingChanges = true;

    public ProductService(Repository<Product> productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository, "productRepository không được null");
    }

    public void add(Product product) {
        synchronized (this.productRepository) {
            this.ensureAcceptingChanges();
            if (product == null) {
                throw new InvalidProductException("Sản phẩm không được null");
            }

            if (product.getQuantity() < 0) {
                throw new InvalidProductException("Số lượng phải >= 0");
            }

            if (product instanceof Food food
                    && food.getExpiryDate().isBefore(food.getManufactureDate())) {
                throw new InvalidProductException("Dữ liệu thực phẩm không hợp lệ");
            }

            if (this.productRepository.findById(product.getCode()) != null) {
                throw new DuplicateCodeException("Mã hàng đã tồn tại: " + product.getCode()
                        + ". Vui lòng nhập mã khác.");
            }

            if (!this.productRepository.add(product)) {
                throw new DuplicateCodeException("Mã hàng đã tồn tại: " + product.getCode()
                        + ". Vui lòng nhập mã khác.");
            }
        }
    }

    // Lab 8 - bài 3 - (a) Thêm ProductService.updateQuantity(code, delta): tìm mã
    // canonical, tính next = Math.addExact(p.getQuantity(), delta); nếu next<0 thì
    // ném InvalidProductException trước khi cập nhật, nếu tràn int thì gói
    // ArithmeticException thành InvalidProductException kèm cause. Chỉ gọi
    // p.setQuantity(next) sau khi hợp lệ.
    public void updateQuantity(String code, int delta) {
        synchronized (this.productRepository) {
            this.ensureAcceptingChanges();
            String canonicalCode;

            try {
                canonicalCode = ProductCodes.normalize(code);
            } catch (IllegalArgumentException e) {
                throw new InvalidProductException("Mã hàng không hợp lệ: " + code, e);
            }

            Product product = this.productRepository.findById(canonicalCode);
            if (product == null) {
                throw new InvalidProductException("Không tìm thấy sản phẩm: " + canonicalCode);
            }

            int nextQuantity;

            try {
                nextQuantity = Math.addExact(product.getQuantity(), delta);
            } catch (ArithmeticException e) {
                throw new InvalidProductException("Số lượng tồn vượt giới hạn số nguyên", e);
            }

            if (nextQuantity < 0) {
                throw new InvalidProductException("Số lượng tồn không được âm");
            }

            product.setQuantity(nextQuantity);
        }
    }

    // set acceptingChanges = false
    public void stopAcceptingChanges() {
        synchronized (this.productRepository) {
            this.acceptingChanges = false;
        }
    }

    private void ensureAcceptingChanges() {
        if (!this.acceptingChanges) {
            throw new InvalidProductException("Kho đang đóng, không thể sửa đổi dữ liệu");
        }
    }
}

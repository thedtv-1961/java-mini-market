package com.minimarket.repository;

import java.util.List;

import com.minimarket.model.Product;

// Lab 5 - bài 4 - (a) tạo ProductRepository và InMemoryProductRepository (mảng tự giãn) trong com.minimarket.repository;
public interface ProductRepository {
    boolean add(Product product);

    Product findByCode(String code);

    List<Product> findByName(String name);

    boolean remove(String code);

    // Lab 6 - bài 1 - (b) cho getAll() trả List<Product>, sửa báo cáo VAT và sắp xếp nhận List;
    List<Product> getAll();

    int size();
}

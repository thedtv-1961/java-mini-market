package com.minimarket.repository;

import com.minimarket.model.Product;

// Lab 5 - bài 4 - (a) tạo ProductRepository và InMemoryProductRepository (mảng tự giãn) trong com.minimarket.repository;
public interface Lab5ProductRepository {
    boolean add(Product product);

    Product findByCode(String code);

    Product[] findByName(String name);

    boolean remove(String code);

    Product[] toArray();

    int size();
}

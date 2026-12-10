package com.minimarket.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;

// Lab 5 - bài 4 - (b) sửa ConsoleMenu nhận ProductRepository qua constructor, bỏ mọi truy cập trực tiếp vào mảng;
public class Lab5InMemoryProductRepository implements Lab5ProductRepository {
    // mấu chốt là thao tác với products này
    private final Map<String, Product> products = new LinkedHashMap<>();

    @Override
    public boolean add(Product product) {
        // Objects.requireNonNull: kiểm tra product có phải null không
        Objects.requireNonNull(product, "product không được null");

        // putIfAbsent: là thêm product vào list products có check key
        // (product.getCode()), nếu key đã tồn tại thì không thể thêm
        return this.products.putIfAbsent(product.getCode(), product) == null;
    }

    @Override
    public Product findByCode(String code) {
        String canonicalCode = ProductCodes.normalize(code);

        return this.products.get(canonicalCode);
    }

    @Override
    public Product[] findByName(String name) {
        String normalizedName = ProductCodes.normalizeName(name).toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<>();

        for (Product product : this.products.values()) {
            String productName = ProductCodes.normalizeName(product.getName()).toLowerCase(Locale.ROOT);

            if (productName.contains(normalizedName)) {
                matches.add(product);
            }
        }

        return matches.toArray(Product[]::new);
    }

    @Override
    public boolean remove(String code) {
        String canonicalCode = ProductCodes.normalize(code);
        return this.products.remove(canonicalCode) != null;
    }

    @Override
    public Product[] toArray() {
        return this.products.values().toArray(Product[]::new);
    }

    @Override
    public int size() {
        return this.products.size();
    }
}

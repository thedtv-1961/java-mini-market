package com.minimarket.comparator;

import java.util.Comparator;

import com.minimarket.model.Product;

// Lab 5 - bài 3 - (b) viết lớp PriceDescComparator và một comparator lớp vô danh theo số lượng tồn tăng dần;
public class PriceDescComparator implements Comparator<Product> {
    @Override
    public int compare(Product left, Product right) {
        // compare theo giá
        return right.getUnitPrice().compareTo(left.getUnitPrice());
    }
}

package com.minimarket.comparator;

import java.util.Comparator;

import com.minimarket.model.Product;
import com.minimarket.model.ProductType;

// Lab 5 - bài 5 - (a) sắp xếp báo cáo theo loại, giá giảm dần, rồi mã.
// ý nghĩa của ví dụ này có mục đích là sắp xếp cùng 1 lúc với nhiều tiêu chí
// trường hợp compare = 0 (2 cái giống nhau) thì sắp xếp theo tiêu chí tiếp theo
public class ReportProductComparator implements Comparator<Product> {
    @Override
    public int compare(Product left, Product right) {
        int typeComparison = Integer.compare(getTypeOrder(left.getType()), getTypeOrder(right.getType()));
        if (typeComparison != 0) {
            return typeComparison;
        }

        // compare trên == 0 thì sắp xếp tiếp theo tiêu chí này
        int priceComparison = right.getUnitPrice().compareTo(left.getUnitPrice());
        if (priceComparison != 0) {
            return priceComparison;
        }

        // compare trên == 0 thì sắp xếp tiếp theo tiêu chí này
        return left.getCode().compareTo(right.getCode());
    }

    private int getTypeOrder(ProductType type) {
        return switch (type) {
            case CROCKERY -> 1;
            case ELECTRONICS -> 2;
            case FOOD -> 3;
        };
    }
}

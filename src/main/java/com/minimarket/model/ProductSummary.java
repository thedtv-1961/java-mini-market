package com.minimarket.model;

import java.math.BigDecimal;

// Lab 1 - bài 5 - (b) tạo record ProductSummary(String code, String name, BigDecimal value) và method toSummary() trong Product;
public record ProductSummary(String code, String name, BigDecimal value) {
}

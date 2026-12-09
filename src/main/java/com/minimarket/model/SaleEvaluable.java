package com.minimarket.model;

import java.time.LocalDate;

// Lab 5 - bài 2 - (a) tạo SaleEvaluable với evaluateSale(LocalDate today); 
public interface SaleEvaluable {
    String evaluateSale(LocalDate today);
}

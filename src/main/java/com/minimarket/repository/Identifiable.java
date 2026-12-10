package com.minimarket.repository;

// Lab 6 - bài 4 - (a) tạo Identifiable, Repository<T extends Identifiable> (có default addAll, findBy) và InMemoryRepository<T> dùng LinkedHashMap; 
public interface Identifiable {
    String getId();
}

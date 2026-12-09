package com.minimarket.repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// Lab 6 - bài 4 - (a) tạo Identifiable, Repository<T extends Identifiable> (có default addAll, findBy) và InMemoryRepository<T> dùng LinkedHashMap; 
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<String, T> items = new LinkedHashMap<>();

    @Override
    public boolean add(T item) {
        Objects.requireNonNull(item, "item không được null");
        Objects.requireNonNull(item.getId(), "id không được null");

        return this.items.putIfAbsent(item.getId(), item) == null;
    }

    @Override
    public T findById(String id) {
        return this.items.get(id);
    }

    @Override
    public List<T> getAll() {
        return new ArrayList<>(this.items.values());
    }

    @Override
    public boolean remove(String id) {
        return this.items.remove(id) != null;
    }

    @Override
    public int size() {
        return this.items.size();
    }
}

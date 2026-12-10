package com.minimarket.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

// Lab 6 - bài 4 - (a) tạo Identifiable, Repository<T extends Identifiable> (có default addAll, findBy) và InMemoryRepository<T> dùng LinkedHashMap; 
public class InMemoryRepository<T extends Identifiable> implements Repository<T> {
    private final Map<String, T> items = new LinkedHashMap<>();

    @Override
    public synchronized boolean add(T item) {
        Objects.requireNonNull(item, "item không được null");
        Objects.requireNonNull(item.getId(), "id không được null");

        return this.items.putIfAbsent(item.getId(), item) == null;
    }

    @Override
    public synchronized T findById(String id) {
        return this.items.get(id);
    }

    @Override
    public synchronized List<T> getAll() {
        return new ArrayList<>(this.items.values());
    }

    @Override
    public synchronized boolean remove(String id) {
        return this.items.remove(id) != null;
    }

    @Override
    public synchronized int size() {
        return this.items.size();
    }

    // Lab 8 - bài 4 - (a) Cài CsvFiles.exportProducts/importProducts theo cùng
    // contract 8 cột, đủ 3 loại; import staging trước khi thay kho bằng
    // replaceAllValidated.
    @Override
    public synchronized void replaceAllValidated(List<T> newItems) {
        Objects.requireNonNull(newItems, "newItems không được null");
        Map<String, T> validatedItems = new LinkedHashMap<>();
        Set<String> ids = new HashSet<>();

        for (T item : newItems) {
            Objects.requireNonNull(item, "item không được null");
            String id = Objects.requireNonNull(item.getId(), "id không được null");
            if (!ids.add(id)) {
                throw new IllegalArgumentException("id bị trùng: " + id);
            }
            validatedItems.put(id, item);
        }

        this.items.clear();

        // copy tất cả cặp key-value từ một Map khác vào Map hiện tại
        this.items.putAll(validatedItems);
    }
}

package com.minimarket.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

// Lab 6 - bài 4 - (a) tạo Identifiable, Repository<T extends Identifiable> (có default addAll, findBy) và InMemoryRepository<T> dùng LinkedHashMap;
// T extends Identifiable: kiểu T phải implement Identifiable, VD:
// Repository<Food> foodRepository
// Food implement Identifiable
public interface Repository<T extends Identifiable> {
    boolean add(T item);

    T findById(String id);

    List<T> getAll();

    boolean remove(String id);

    int size();

    // Lab 8 - bài 4 - (a) Cài CsvFiles.exportProducts/importProducts theo cùng
    // contract 8 cột, đủ 3 loại; import staging trước khi thay kho bằng
    // replaceAllValidated.
    void replaceAllValidated(List<T> newItems);

    default int addAll(List<T> items) {
        Objects.requireNonNull(items, "items không được null");

        int addedCount = 0;

        for (T item : items) {
            if (this.add(item)) {
                addedCount++;
            }
        }

        return addedCount;
    }

    default List<T> findBy(Predicate<T> condition) {
        Objects.requireNonNull(condition, "condition không được null");

        List<T> matches = new ArrayList<>();

        for (T item : this.getAll()) {
            if (condition.test(item)) {
                matches.add(item);
            }
        }

        return matches;
    }
}

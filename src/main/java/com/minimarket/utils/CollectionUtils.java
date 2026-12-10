package com.minimarket.utils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 6 - bài 2 - (a) viết static <T> List<T> filter(List<T> list, Predicate<T> condition) trong lớp CollectionUtils;
public class CollectionUtils {
    // Lab 6 - bài 2 - (a) viết static <T> List<T> filter(List<T> list, Predicate<T>
    // condition) trong lớp CollectionUtils;
    // Predicate: là một kiểu hàm trong java, nhận vào một giá trị kiểu T và trả về
    // true hoặc false để cho biết giá trị đó có thỏa điều kiện hay không
    public static <T> List<T> filter(List<T> list, Predicate<T> condition) {
        List<T> filteredList = new ArrayList<>();

        for (T item : list) {
            // .test(): gọi predicate condition để kiểm tra item có thỏa điều kiện hay không
            if (condition.test(item)) {
                filteredList.add(item);
            }
        }

        return filteredList;
    }

    // Lab 6 - bài 2 - (b) khai báo các predicate lowStock (0 < tồn < 10, thống nhất
    // với Bài 2), expired, electronics;
    public static final Predicate<Product> lowStock = product -> product.getQuantity() > 0
            && product.getQuantity() < 10;
    // ExpiryDate < now
    public static final Predicate<Product> expired = product -> product instanceof Food food
            && food.getExpiryDate().isBefore(LocalDate.now());
    // chỉ lấy loại Electronics
    public static final Predicate<Product> electronics = product -> product instanceof Electronics;
}

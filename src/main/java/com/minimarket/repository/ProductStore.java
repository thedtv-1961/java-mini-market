package com.minimarket.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.minimarket.comparator.PriceDescComparator;
import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;

// Lab 6 - bài 1 - (a) thay Product[] và biến đếm trong lớp quản lý kho bằng Map<String, Product> kiểu LinkedHashMap;
public class ProductStore {
    private final Map<String, Product> items = new LinkedHashMap<>();

    public int indexOf(String code) {
        String canonicalCode = ProductCodes.normalize(code);
        int index = 0;

        // keySet: trả về keys bên PHP là array_keys
        for (String productCode : this.items.keySet()) {
            if (productCode.equals(canonicalCode)) {
                return index;
            }
            index++;
        }
        return -1;
    }

    public boolean remove(String code) {
        String canonicalCode = ProductCodes.normalize(code);
        return this.items.remove(canonicalCode) != null;
    }

    public boolean deleteByCode(String code) {
        return this.remove(code);
    }

    public List<Product> findByName(String name) {
        String normalizedName = ProductCodes.normalizeName(name).toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<>();

        for (Product product : this.items.values()) {
            String productName = ProductCodes.normalizeName(product.getName()).toLowerCase(Locale.ROOT);
            if (productName.contains(normalizedName)) {
                matches.add(product);
            }
        }

        // convert sang kiểu array
        // phải có `Product[]::new` vì để cho array biết kiểu mảng này là gì
        // return matches.toArray(Product[]::new);

        return matches;
    }

    public boolean add(Product product) {
        if (this.items.containsKey(product.getCode())) {
            return false;
        }

        this.items.put(product.getCode(), product);
        return true;
    }

    public void printAll() {
        int nameWidth = "Tên".length();
        int unitPriceWidth = "Đơn giá".length();
        int inventoryValueWidth = "Giá trị".length();

        // giống bên PHP là array_values()
        for (Product product : this.items.values()) {
            nameWidth = Math.max(nameWidth, product.getName().length());
            unitPriceWidth = Math.max(unitPriceWidth, product.getUnitPrice().toPlainString().length());
            inventoryValueWidth = Math.max(inventoryValueWidth, product.inventoryValue().toPlainString().length());
        }

        StringBuilder table = new StringBuilder();
        table.append(String.format(Locale.ROOT, "%-5s | %-" + nameWidth + "s | %8s | %"
                + unitPriceWidth + "s | %" + inventoryValueWidth + "s%n",
                "Mã", "Tên", "Số lượng", "Đơn giá", "Giá trị"));

        for (Product product : this.items.values()) {
            table.append(String.format(Locale.ROOT, "%-5s | %-" + nameWidth + "s | %8d | %"
                    + unitPriceWidth + "s | %" + inventoryValueWidth + "s%n",
                    product.getCode(), product.getName(), product.getQuantity(),
                    product.getUnitPrice().toPlainString(), product.inventoryValue().toPlainString()));
        }

        System.out.print(table);
    }

    public void sortByCode() {
        this.sort(Comparator.comparing(Product::getCode));
    }

    public void sortByPriceDesc() {
        // this.sort(new PriceDescComparator());
        this.sort(Comparator.comparing(Product::getUnitPrice).reversed());
    }

    public void sortByQuantityAsc() {
        // this.sort((left, right) -> Integer.compare(left.getQuantity(), right.getQuantity()));
        this.sort(Comparator.comparing(Product::getQuantity));
    }

    // public Product[] toArray() {
    //     return this.items.values().toArray(Product[]::new);
    // }

    public List<Product> getAll() {
        return new ArrayList<>(this.items.values());
    }

    private void sort(Comparator<Product> comparator) {
        List<Product> products = new ArrayList<>(this.items.values());
        products.sort(comparator);

        // clear toàn bộ items trong map
        this.items.clear();

        for (Product product : products) {
            this.items.put(product.getCode(), product);
        }
    }
}

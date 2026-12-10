package com.minimarket.demos;

// Bản không đồng bộ để minh họa race condition.
public class UnsafeStockCounter {
    private int stock;

    public void addStock(int amount) {
        stock += amount;
    }

    public int getStock() {
        return stock;
    }
}

package com.minimarket.demos;

// Lab 7 - bài 2 - (d) Test amount 0/-1 bị từ chối không làm tăng tồn. Lab StockCounters với hai khóa riêng chỉ làm thêm khi hai bộ đếm độc lập, không dùng để đảm bảo một giao dịch nhiều biến.
public class Lab7_Q3_D_StockCounterValidationDemo {
    public static void main(String[] args) {
        StockCounter stockCounter = new StockCounter();
        stockCounter.addStock(10);

        checkRejectedRemoval(stockCounter, 0);
        checkRejectedRemoval(stockCounter, -1);
    }

    private static void checkRejectedRemoval(StockCounter stockCounter, int amount) {
        int oldStock = stockCounter.getStock();

        try {
            stockCounter.removeStock(amount);
            throw new IllegalStateException("Phải từ chối số lượng xuất " + amount + ".");
        } catch (IllegalArgumentException e) {
            if (stockCounter.getStock() != oldStock) {
                throw new IllegalStateException("Tồn kho đã thay đổi sau thao tác bị từ chối.");
            }

            System.out.println("Đã từ chối xuất " + amount + "; tồn kho vẫn là " + oldStock + ".");
        }
    }
}

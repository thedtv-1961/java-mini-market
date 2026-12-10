package com.minimarket.demos;

// Lab 7 - bài 2 - (d) Kiểm tra dữ liệu không hợp lệ và tràn int không đổi tồn kho.
public class Lab7_Q2_D_StockCounterValidationDemo {
    public static void main(String[] args) {
        StockCounter stockCounter = new StockCounter();

        checkRejectedAddition(stockCounter, -1);
        checkRejectedAddition(stockCounter, 0);

        // làm cho stock đầy sau đó thêm sp vào stock sẽ ko đc
        stockCounter.addStock(Integer.MAX_VALUE);
        // ko tăng đc 
        checkRejectedAddition(stockCounter, 1);
    }

    private static void checkRejectedAddition(StockCounter stockCounter, int amount) {
        int oldStock = stockCounter.getStock();

        try {
            stockCounter.addStock(amount);
            throw new IllegalStateException("sai phải từ chối số lượng " + amount + ".");
        } catch (IllegalArgumentException | ArithmeticException e) {
            if (stockCounter.getStock() != oldStock) {
                throw new IllegalStateException("Tồn kho đã thay đổi sau thao tác bị từ chối.");
            }

            System.out.println("Đã từ chối " + amount + "; tồn kho vẫn là " + oldStock + ".");
        }
    }
}

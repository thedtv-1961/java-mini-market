package com.minimarket.demos;

// Lab 7 - bài 2 - (a) Dùng StockCounter độc lập ở 2.5, tồn ban đầu 0; 2 luồng mỗi luồng addStock(1) 10.000 lần, join trước khi đọc tổng. 
public class Lab7_Q2_A_StockCounterDemo {
    public static void main(String[] args) throws InterruptedException {
        StockCounter stockCounter = new StockCounter();

        Runnable addStockTask = () -> {
            for (int i = 0; i < 10000; i++) {
                stockCounter.addStock(1);
            }
        };

        Thread firstThread = new Thread(addStockTask);
        Thread secondThread = new Thread(addStockTask);

        // cho 2 thread cùng chạy
        firstThread.start();
        secondThread.start();

        firstThread.join();
        secondThread.join();

        // Lab 7 - bài 2 - (c) Bản synchronized phải đạt tổng 20000 khi mọi task hoàn tất không lỗi.
        int totalStock = stockCounter.getStock();

        // ko bị ghi đè giữa các lần chạy tread do được lock bằng synchronized
        System.out.println("Tổng tồn kho: " + totalStock);

        if (totalStock != 20_000) {
            throw new IllegalStateException("Tổng tồn kho phải bằng 20000.");
        }
    }
}

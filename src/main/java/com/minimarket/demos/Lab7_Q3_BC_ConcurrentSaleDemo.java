package com.minimarket.demos;

import java.util.concurrent.atomic.AtomicInteger;

// Lab 7 - bài 2 - (b) Hai luồng cùng xin xuất 60 từ tồn 100; đếm giao dịch thành công bằng AtomicInteger, đọc tổng sau join.
// Lab 7 - bài 2 - (c) Assert đúng 1 thành công, 1 bị từ chối, tồn cuối 40; không quy định quầy nào thắng. 
public class Lab7_Q3_BC_ConcurrentSaleDemo {
    public static void main(String[] args) throws InterruptedException {
        StockCounter stockCounter = new StockCounter();
        stockCounter.addStock(100);

        // AtomicInteger là một kiểu số nguyên để nhiều luồng cùng cập nhật an toàn
        AtomicInteger successfulSales = new AtomicInteger(0);
        AtomicInteger rejectedSales = new AtomicInteger(0);

        Runnable firstSaleTask = () -> sellStock(stockCounter, successfulSales, rejectedSales, "Quầy 1");
        Runnable secondSaleTask = () -> sellStock(stockCounter, successfulSales, rejectedSales, "Quầy 2");

        Thread firstThread = new Thread(firstSaleTask);
        Thread secondThread = new Thread(secondSaleTask);

        firstThread.start();
        secondThread.start();

        firstThread.join();
        secondThread.join();

        // ban đầu cả 2 firstSaleTask secondSaleTask đều có stock dùng chung là 100
        // luồng 1: -60 = 40
        // luồng 2: -60 không được vì nếu 40-60 sẽ cho ra kết quả âm
        int successfulSaleCount = successfulSales.get();
        int rejectedSaleCount = rejectedSales.get();
        int finalStock = stockCounter.getStock();

        System.out.println("Số lần thực hiện thành công: " + successfulSaleCount);
        System.out.println("Số lần bị từ chối: " + rejectedSaleCount);
        System.out.println("Tồn kho cuối: " + finalStock);

        if (successfulSaleCount != 1) {
            throw new IllegalStateException("Phải có đúng 1 giao dịch thành công.");
        }

        if (rejectedSaleCount != 1) {
            throw new IllegalStateException("Phải có đúng 1 giao dịch bị từ chối.");
        }

        if (finalStock != 40) {
            throw new IllegalStateException("Tồn kho cuối phải bằng 40.");
        }
    }

    private static void sellStock(StockCounter stockCounter, AtomicInteger successfulSales,
                                 AtomicInteger rejectedSales, String counterName) {
        try {
            stockCounter.removeStock(60);
            successfulSales.incrementAndGet();
            System.out.println(counterName + " xuất hàng thành công.");
        } catch (IllegalStateException e) {
            rejectedSales.incrementAndGet();
            System.out.println(counterName + ": Không đủ hàng.");
        }
    }
}

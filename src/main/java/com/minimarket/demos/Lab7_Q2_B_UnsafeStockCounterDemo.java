package com.minimarket.demos;

// Lab 7 - bài 2 - (b) Tạm bỏ đồng bộ trong bản demo UNSAFE, ghi kết quả 5 lần và giải thích một interleaving mất cập nhật; không bắt buộc ngẫu nhiên phải xuất hiện lỗi. 
// Lab 7 - bài 2 - (b) Minh họa bộ đếm tồn kho không đồng bộ.
public class Lab7_Q2_B_UnsafeStockCounterDemo {
    public static void main(String[] args) throws InterruptedException {
        for (int run = 1; run <= 5; run++) {
            // Kết quả sai có thể xảy ra do cập nhật bị ghi đè.
            // ban đầu tồn 5, cả hai luồng cùng đọc 5, cùng tính 6 rồi cùng ghi 6.
            // sau hai lần nhập tồn là 7, nhưng một lần nhập bị mất
            UnsafeStockCounter stockCounter = new UnsafeStockCounter();

            Runnable addStockTask = () -> {
                for (int i = 0; i < 10000; i++) {
                    stockCounter.addStock(1);
                }
            };

            Thread firstThread = new Thread(addStockTask);
            Thread secondThread = new Thread(addStockTask);

            firstThread.start();
            secondThread.start();

            firstThread.join();
            secondThread.join();

            System.out.println("Lần " + run + ": tổng tồn kho = " + stockCounter.getStock());
        }
    }
}

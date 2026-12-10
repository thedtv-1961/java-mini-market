package com.minimarket.demos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

// Lab 7 - bài 5 - (a) Tạo StockLedgerDemo RIÊNG với ConcurrentHashMap<String,Integer>, không thêm nguồn tồn kho thứ hai vào Mini Project. Nhập 1 bằng merge/Math.addExact, xuất1 bằng computeIfPresent: kiểm tra đủ hàng rồi trừ nguyên tử, trả rõ true/false; mapping không xóa key. 
// demo tồn kho riêng, không dùng làm nguồn tồn kho của Mini Project.
// cái demo này là cách để làm thế nào quản lý giá trị khi làm việc với nhiều threads chạy song song
// Lab 7 - bài 5 - (b) Tồn ban đầu 100, chạy 5000 task nhập1 và 5000 task xin xuất1 bằng virtual threads; giữ và get mọi Future, đếm nhập thành công, xuất thành công và xuất bị từ chối. 
// nó có ý nghĩa là cho chạy song song nhiều threads đẻ xem kho có update đúng ko
public class StockLedgerDemo {
    // ConcurrentHashMap giống Map nhưng nó dùng trong thread để update dữ liệu an
    // toàn, giống kiểu AtomicInteger
    private final ConcurrentHashMap<String, Integer> stockByCode = new ConcurrentHashMap<>();

    public void addOne(String productCode) {
        // merge: thêm hoặc gộp dựa vào key
        stockByCode.merge(productCode, 1, Math::addExact);
    }

    public boolean sellOne(String productCode) {
        // tác dụng giống kiểu AtomicInteger
        AtomicBoolean sold = new AtomicBoolean(false);

        // computeIfPresent: nếu tìm thấy key thì mới chạy
        stockByCode.computeIfPresent(productCode, (code, currentStock) -> {
            if (currentStock >= 1) {
                sold.set(true);
                return currentStock - 1;
            }

            return currentStock;
        });

        return sold.get();
    }

    public int getStock(String productCode) {
        return stockByCode.getOrDefault(productCode, 0);
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // - bắt đầu 100 sp
        // - gửi 5.000 task nhập + gửi 5.000 task xuất
        // - virtual thread chạy các yêu cầu
        // chỗ này nó ko sai đc là vì đang dùng ConcurrentHashMap có merge,
        // computeIfPresent update data an toàn
        StockLedgerDemo ledger = new StockLedgerDemo();
        String productCode = "F01";
        // tồn 100
        int initialStock = 100;
        int taskCount = 5000;

        // Tạo tồn kho ban đầu trước khi bắt đầu các task.
        for (int i = 0; i < initialStock; i++) {
            ledger.addOne(productCode);
        }

        List<Future<Boolean>> addFutures = new ArrayList<>();
        List<Future<Boolean>> sellFutures = new ArrayList<>();
        int successfulAdds = 0;
        int successfulSales = 0;
        int rejectedSales = 0;

        // newVirtualThreadPerTaskExecutor() là tạo một ExecutorService để chạy mỗi task
        // bằng một virtual thread riêng
        // 5000 lần -> 2 list => 10 000 taskss và tạo ra 10 000 virtual thread cho mỗi
        // task
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < taskCount; i++) {
                // submit: gửi đoạn code này cho executor chạy
                addFutures.add(executor.submit(() -> {
                    ledger.addOne(productCode);
                    return true;
                }));
                sellFutures.add(executor.submit(() -> ledger.sellOne(productCode)));
            }

            for (Future<Boolean> future : addFutures) {
                // chờ
                if (future.get()) {
                    successfulAdds++;
                }
            }

            for (Future<Boolean> future : sellFutures) {
                if (future.get()) {
                    successfulSales++;
                } else {
                    rejectedSales++;
                }
            }
        }

        int finalStock = ledger.getStock(productCode);

        System.out.println("Nhập thành công: " + successfulAdds);
        System.out.println("Xuất thành công: " + successfulSales);
        System.out.println("Xuất bị từ chối: " + rejectedSales);
        System.out.println("Tồn kho cuối: " + finalStock);

        if (successfulAdds != taskCount) {
            throw new IllegalStateException("Phải có 5000 lần nhập thành công.");
        }

        if (successfulSales + rejectedSales != taskCount) {
            throw new IllegalStateException("Tổng số lần xuất phải bằng 5000.");
        }

        if (finalStock != initialStock + successfulAdds - successfulSales) {
            throw new IllegalStateException("Tồn kho cuối không đúng với số giao dịch.");
        }

        if (finalStock < 0) {
            throw new IllegalStateException("Tồn kho không được âm.");
        }

        compareWithUnsafeGetPut(productCode);
    }

    private static void compareWithUnsafeGetPut(String productCode)
            throws InterruptedException, ExecutionException {
        ConcurrentHashMap<String, Integer> unsafeStockByCode = new ConcurrentHashMap<>();
        unsafeStockByCode.put(productCode, 0);

        // CountDownLatch là để một thread chờ cho đến khi các thread khác hoàn thành một việc nào đó
        CountDownLatch bothWorkersRead = new CountDownLatch(2);
        CountDownLatch allowWorkersToWrite = new CountDownLatch(1);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Integer> firstFuture = executor.submit(
                    () -> unsafeAddOne(unsafeStockByCode, productCode, bothWorkersRead, allowWorkersToWrite));
            Future<Integer> secondFuture = executor.submit(
                    () -> unsafeAddOne(unsafeStockByCode, productCode, bothWorkersRead, allowWorkersToWrite));

            // Chỉ cho ghi sau khi cả hai worker đã đọc cùng một giá trị cũ.
            bothWorkersRead.await();
            // điều khiển thứ tự bằng CountDownLatch để làm lỗi
            allowWorkersToWrite.countDown();

            System.out.println("UNSAFE: worker 1 đã đọc " + firstFuture.get());
            System.out.println("UNSAFE: worker 2 đã đọc " + secondFuture.get());
            System.out.println("UNSAFE: tồn cuối = " + unsafeStockByCode.get(productCode)
                    + " (mong đợi 2 lần nhập nhưng mất một lần cập nhật).");
        }
    }

    private static int unsafeAddOne(ConcurrentHashMap<String, Integer> stockByCode, String productCode,
                                    CountDownLatch bothWorkersRead, CountDownLatch allowWorkersToWrite)
            throws InterruptedException {
        int oldStock = stockByCode.get(productCode);
        bothWorkersRead.countDown();
        allowWorkersToWrite.await();

        // thực thi
        stockByCode.put(productCode, oldStock + 1);
        return oldStock;
    }
}

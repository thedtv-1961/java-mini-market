package com.minimarket.demos;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

// Lab 7 - bài 5 - (c) So sánh với bản get/put UNSAFE qua interleaving, không bắt buộc mỗi lần chạy phải sai. 
public class Lab7_Q5_D_FutureResultsDemo {
    private static final long SHUTDOWN_TIMEOUT_SECONDS = 5;

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        ReportSnapshot snapshot = new ReportSnapshot(
                27, new BigDecimal("11140000"), new BigDecimal("547200"), "bình thường");

        checkAllReportsSucceed(snapshot);
        checkOneReportFailureDoesNotHideOtherResults(snapshot);
    }

    private static List<Future<String>> runReportTasks(ReportSnapshot snapshot, boolean failVatReport)
            throws InterruptedException {
        List<Callable<String>> tasks = new ArrayList<>();

        // thêm vào 3 tasks (nội dung task có chứa logic)
        tasks.add(() -> "Báo cáo tồn kho: " + snapshot.totalQuantity()
                + ", giá trị: " + snapshot.inventoryValue().toPlainString());
        tasks.add(() -> {
            if (failVatReport) {
                throw new IOException("Lỗi giả lập khi xuất báo cáo VAT");
            }
            return "Báo cáo VAT: " + snapshot.totalVat().toPlainString();
        });
        tasks.add(() -> "Báo cáo mức bán: " + snapshot.salesLevel());

        // 3 tasks
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            return executor.invokeAll(tasks); // invokeAll
        } finally {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                    if (!executor.awaitTermination(SHUTDOWN_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Executor chưa dừng sau thời gian chờ.");
                    }
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
                throw e;
            }
        }
    }

    private static void checkAllReportsSucceed(ReportSnapshot snapshot)
            throws InterruptedException, ExecutionException {
        List<Future<String>> futures = runReportTasks(snapshot, false);

        checkResult(futures.get(0), "Báo cáo tồn kho: 27, giá trị: 11140000");
        checkResult(futures.get(1), "Báo cáo VAT: 547200");
        checkResult(futures.get(2), "Báo cáo mức bán: bình thường");

        System.out.println("Đã kiểm tra kết quả của cả 3 Future thành công.");
    }

    private static void checkOneReportFailureDoesNotHideOtherResults(ReportSnapshot snapshot)
            throws InterruptedException, ExecutionException {
        List<Future<String>> futures = runReportTasks(snapshot, true);

        checkResult(futures.get(0), "Báo cáo tồn kho: 27, giá trị: 11140000");
        checkIOException(futures.get(1)); // fail
        checkResult(futures.get(2), "Báo cáo mức bán: bình thường");

        System.out.println("Đã nhận được hai báo cáo và phát hiện IOException ở Future còn lại.");
    }

    private static void checkResult(Future<String> future, String expectedResult)
            throws InterruptedException, ExecutionException {
        String actualResult = future.get();
        if (!expectedResult.equals(actualResult)) {
            throw new IllegalStateException("Kết quả không đúng. Mong đợi: " + expectedResult
                    + ", thực tế: " + actualResult);
        }
    }

    private static void checkIOException(Future<String> future)
            throws InterruptedException, ExecutionException {
        try {
            future.get();
            throw new IllegalStateException("Future báo cáo VAT lẽ ra phải thất bại bằng IOException.");
        } catch (ExecutionException e) {
            if (!(e.getCause() instanceof IOException)) {
                throw new IllegalStateException("Future thất bại nhưng nguyên nhân không phải IOException.", e);
            }
        }
    }

    private record ReportSnapshot(int totalQuantity, BigDecimal inventoryValue,
            BigDecimal totalVat, String salesLevel) {
    }
}

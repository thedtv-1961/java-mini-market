package com.minimarket.task;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

// Lab 7 - bài 4 - (a) Thay AutoSaveTask bằng scheduler ở 3.1 và cùng SnapshotWriter ở 3.2; xử lý lỗi task và shutdown có kiểm tra. 
// cái này cũng tương tự như AutoSaveTask nhưng sử dụng ScheduledExecutorService có sẵn không cần handle thủ công
public class AutoSaveScheduler {
    private static final long SAVE_INTERVAL_SECONDS = 5;

    private final SnapshotWriter writer;

    // khác với AutoSaveTask là sẽ ko tự quản lí việc loop, sleep nữa mà sẽ sử dụng
    // ScheduledExecutorService
    // cái này tự quản lí sleep, loop, có thể hủy, bắt đầu, tắt... ko cần vòng lặp
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> saveTask;

    public AutoSaveScheduler(SnapshotWriter writer) {
        this.writer = Objects.requireNonNull(writer, "writer không được null");
    }

    public void start() {
        // cách lên lịch  cho ScheduledExecutorService
        this.saveTask = this.scheduler.scheduleWithFixedDelay(
                () -> {
                    try {
                        this.writer.saveSnapshot();
                    } catch (IOException e) {
                        System.err.println("Không thể tự động lưu kho: " + e.getMessage());
                    } catch (RuntimeException e) {
                        System.err.println("Lỗi khi chạy tác vụ tự động lưu: " + e.getMessage());
                    }
                },
                0,
                SAVE_INTERVAL_SECONDS, // sleep 5s
                TimeUnit.SECONDS); // tính theo giây
    }

    public boolean stop(long timeout, TimeUnit unit) {
        if (this.saveTask != null) {
            // cancel() : yêu cầu ko chạy các lần tiếp theo
            // false:  : ko ngắt ngang nếu có 1 thread nào đang chạy, chờ cho nó chạy xong
            this.saveTask.cancel(false);
        }

        // dừng nhưng vẫn chờ các thread chạy xong
        this.scheduler.shutdown();

        try {
            // chờ scheduler dừng tối đa trong khoảng thời gian timeout
            if (!this.scheduler.awaitTermination(timeout, unit)) {
                // bắt buộc dừng cho dù là có thread đang chạy
                this.scheduler.shutdownNow();
                return this.scheduler.awaitTermination(timeout, unit);
            }
            return true;
        } catch (InterruptedException e) {
            this.scheduler.shutdownNow();
            Thread.currentThread().interrupt();
            return false;
        }
    }
}

package com.minimarket.task;

import java.io.IOException;
import java.util.Objects;

// Lab 7 - bài 1 - (b) AutoSaveTask ngủ khoảng 5 giây giữa các lượt, bắt IOException để báo lỗi; InterruptedException thì khôi phục cờ và thoát run. Dùng non-daemon, không dựa vào priority. 
// cách implement Runnable
// nó ko 
public class AutoSaveTask implements Runnable {
    private static final long SAVE_INTERVAL_MILLISECONDS = 5000; // sleep 5s

    private final SnapshotWriter writer;

    public AutoSaveTask(SnapshotWriter writer) {
        this.writer = Objects.requireNonNull(writer, "writer không được null");
    }

    @Override
    public void run() {
        while (true) {
            try {
                this.writer.saveSnapshot();
            } catch (IOException e) {
                System.err.println("Không thể tự động lưu kho: " + e.getMessage());
            }

            // giữa các lần gọi saveSnapshot sẽ sleep 5s
            // bên chỗ menu sau khi dừng sẽ gửi tín hiẹu interrupt làm thow
            // InterruptedException
            try {
                Thread.sleep(SAVE_INTERVAL_MILLISECONDS);
            } catch (InterruptedException e) {
                // trong hàm interrupt() có 1 cái cờ là `interrupted` vì lúc đang chạy sleep()
                // thì cờ đang là true
                // nên chỗ này phải gọi interrupt() để set lại cờ
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}

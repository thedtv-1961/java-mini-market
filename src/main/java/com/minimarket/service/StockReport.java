package com.minimarket.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;

// Lab 3 - bài 5 - (a) tạo lớp StockReport nhận Clock qua constructor;
public class StockReport {
    // Lab 3 - bài 5 - (c) in tiêu đề báo cáo kèm thời điểm ZonedDateTime múi giờ
    // Asia/Ho_Chi_Minh theo mẫu dd/MM/yyyy HH:mm XXX;
    private static final ZoneId REPORT_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter REPORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm XXX");

    // khi test đừng dùng LocalDate.now() rất khó kiểm soát nên dùng Clock nhận từ
    // bên ngoài
    private final Clock clock;

    public StockReport(Clock clock) {
        this.clock = clock;
    }

    // Lab 3 - bài 5 - (b) tính số ngày còn hạn và số ngày lưu kho bằng
    // ChronoUnit.DAYS.between;
    public long daysUntilExpiry(Product product) {
        LocalDate today = LocalDate.now(this.clock);
        // ChronoUnit Tổng số đơn vị (ngày, tuần, tháng…) giữa hai thời điểm
        // còn những cái khác như Period: Khoảng theo lịch: bao nhiêu năm+tháng+ngày
        // Duration: bao nhiêu giờ+phút+giây
        return ChronoUnit.DAYS.between(today, ((Food) product).getExpiryDate());
    }

    public long daysInStock(Product product) {
        LocalDate today = LocalDate.now(this.clock);
        return ChronoUnit.DAYS.between(((Crockery) product).getImportDate(), today);
    }

    // Lab 3 - bài 5 - (c) in tiêu đề báo cáo kèm thời điểm ZonedDateTime múi giờ
    // Asia/Ho_Chi_Minh theo mẫu dd/MM/yyyy HH:mm XXX;
    public void printHeader() {
        ZonedDateTime reportTime = ZonedDateTime.now(this.clock).withZoneSameInstant(REPORT_ZONE);
        System.out.println("Báo cáo tồn kho (" + REPORT_DATE_FORMATTER.format(reportTime) + "):");
    }
}

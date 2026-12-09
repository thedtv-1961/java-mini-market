package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import com.minimarket.model.Product;
import com.minimarket.model.Crockery;
import com.minimarket.model.Food;
import com.minimarket.service.StockReport;

// Lab 3 - bài 5 - (d) trong Main chạy báo cáo với Clock.fixed ngày 12/10/2026.
public class Lab3_Q5_D_StockReportDemo {
    public static void main(String[] args) {
        ZoneId reportZone = ZoneId.of("Asia/Ho_Chi_Minh");
        Instant fixedInstant = Instant.parse("2026-10-12T00:00:00Z");
        Clock fixedClock = Clock.fixed(fixedInstant, reportZone); // fix ngày 12/10/2026

        StockReport stockReport = new StockReport(fixedClock);
        stockReport.printHeader();

        // check số ngày đã đc lưu trong kho
        Product crockery = new Crockery("C01", "Bát sứ", 10, new BigDecimal("45000"),
                "Nhà sản xuất C", LocalDate.of(2026, 9, 1));
        System.out.println(crockery.getName() + " | lưu kho " + stockReport.daysInStock(crockery) + " ngày");

        // check hạn bao nhiêu ngày
        Product food = new Food("F01", "Sữa tươi", 10, new BigDecimal("32000"),
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 10, 5), "Nhà cung cấp F");
        long daysUntilExpiry = stockReport.daysUntilExpiry(food);
        System.out.println(food.getName() + " | quá hạn " + Math.abs(daysUntilExpiry) + " ngày");
    }
}

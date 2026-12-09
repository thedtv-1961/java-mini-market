package com.minimarket.demos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.minimarket.ConsoleDateFormats;

// Lab 8 - bài 1 - (c) thử nhập abc, -, 2026-13-01.
// -nhập abc cho số lượng thì báo lỗi và hỏi lại;nhập ngày console 31/02/2026(định dạng dd/MM/uuuu thống nhất Bài 3)thì báo Ngày không hợp lệ và hỏi lại;nhập ngày hợp lệ 15/12/2026 được chấp nhận.Chương trình không thoát và không lộ stack trace cho người dùng.CSV là định dạng trao đổi dữ liệu riêng,luôn dùng ISO uuuu-MM-dd(ví dụ 2026-12-15);file CSV chứa 2026-13-01 phải bị từ chối mà không thay đổi kho.
public class Lab8_Q1_A_InputValidationDemo {
    public static void main(String[] args) throws IOException {
        try (Scanner scanner = new Scanner(System.in)) {
            int quantity = readInt(scanner, "Nhập số lượng (thử abc hoặc - trước): ");
            LocalDate date = readDate(scanner, "Nhập ngày (dd/MM/uuuu, thử 31/02/2026 trước): ");

            System.out.println("Số lượng được chấp nhận: " + quantity);
            System.out.println("Ngày được chấp nhận: " + ConsoleDateFormats.format(date));
        }

        demonstrateInvalidCsvDoesNotChangeInventory();
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().strip();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' không phải số nguyên, vui lòng nhập lại.");
            }
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().strip();

            try {
                // parse
                return LocalDate.parse(input, ConsoleDateFormats.CONSOLE_DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ: " + input + ". Vui lòng nhập lại.");
            }
        }
    }

    private static void demonstrateInvalidCsvDoesNotChangeInventory() throws IOException {
        List<String> inventory = new ArrayList<>(List.of("F01,Sản phẩm hiện có"));
        List<String> inventoryBeforeImport = new ArrayList<>(inventory);

        // cách tạo file
        Path demoDirectory = Path.of(""); // thư mục hiện tại
        Path csvFile = Files.createTempFile(demoDirectory, "mini-market-invalid-date-", ".csv");

        try {
            Files.writeString(csvFile, "type,code,name,quantity,unitPrice,extra1,extra2,extra3\n"
                    + "FOOD,F02,Sữa mới,5,32000,2026-12-01,2026-13-01,NCC\n");

            try {
                importCsvSnapshot(csvFile, inventory);
                System.out.println("CSV được nhập.");
            } catch (DateTimeParseException e) {
                System.out.println("Từ chối CSV: ngày phải theo định dạng ISO uuuu-MM-dd.");
            }

            System.out.println("Kho sau khi thử nhập CSV: " + inventory);
            System.out.println("Kho không đổi: " + inventory.equals(inventoryBeforeImport));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static void importCsvSnapshot(Path csvFile, List<String> inventory) throws IOException {
        List<String> importedProducts = new ArrayList<>();
        // cách implement đọc giống C#
        List<String> lines = Files.readAllLines(csvFile);

        for (int i = 1; i < lines.size(); i++) {
            String[] columns = lines.get(i).split(",", -1);
            if (columns.length != 8) {
                throw new IllegalArgumentException("Dòng CSV phải có đúng 8 cột.");
            }

            if ("FOOD".equals(columns[0])) {
                LocalDate.parse(columns[5]);
                LocalDate.parse(columns[6]);
            } else if ("CROCKERY".equals(columns[0])) {
                LocalDate.parse(columns[6]);
            }

            importedProducts.add(columns[1] + "," + columns[2]);
        }

        // Chỉ thay kho sau khi mọi dòng đã parse hợp lệ.
        inventory.clear();
        inventory.addAll(importedProducts);
    }
}

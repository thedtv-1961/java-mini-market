package com.minimarket.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

import com.minimarket.ConsoleDateFormats;
import com.minimarket.comparator.PriceDescComparator;
import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.SaleEvaluable;
import com.minimarket.repository.Lab5ProductRepository;

public class Lab5ConsoleMenu {
    private final Lab5ProductRepository productRepository;

    public Lab5ConsoleMenu(Lab5ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void run() {
        // Lab 2 - bài 1 - (c) viết menu do-while
        Scanner sc = new Scanner(System.in);
        int choice;
        do {
            System.out.println("""
                    ===== JAVA MINI MARKET =====
                    1. Xem danh sách
                    2. Thêm hàng
                    3. Tìm theo mã
                    4. Báo cáo tồn kho
                    5. Báo cáo VAT
                    6. Báo cáo mức bán
                    7. Sắp xếp
                    0. Thoát""");
            choice = this.readInt(sc, "Chọn: ", 0, 7);

            // Lab 2 - bài 1 - (d) rẽ nhánh bằng switch; lựa chọn ngoài 0–4 in thông báo
            // lỗi;
            switch (choice) {
                case 1:
                    this.listProducts();
                    break;
                case 2:
                    this.addProduct(sc);
                    break;
                case 3:
                    Product foundProduct = findByCode(sc);

                    if (foundProduct == null) {
                        System.out.println("Không tìm thấy sản phẩm");
                    } else {
                        System.out.println(foundProduct.toString(LocalDate.now()));
                    }

                    break;
                case 4:
                    this.reportInventory();
                    break;
                case 5:
                    this.reportVat();
                    break;
                case 6:
                    this.reportSales();
                    break;
                case 7:
                    this.sortProducts(sc);
                    break;
                case 0:
                    System.out.println("Tạm biệt!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ");
            }
        } while (choice != 0);
    }

    // Hiển thị toàn bộ danh sách
    private void listProducts() {
        LocalDate today = LocalDate.now();

        for (Product product : this.productRepository.toArray()) {
            System.out.println(product.toString(today));
        }
    }

    // Lab 5 - bài 3 - (c) thêm menu "Sắp xếp" cho chọn 1 trong 3 tiêu chí và in
    // danh sách sau khi Arrays.sort.
    private void sortProducts(Scanner sc) {
        System.out.println("""
                Sắp xếp theo:
                1. Mã tăng dần
                2. Giá giảm dần
                3. Số lượng tồn tăng dần
                0. Quay lại""");
        int choice = this.readInt(sc, "Sắp xếp theo: ", 0, 3);
        Product[] products = this.productRepository.toArray();

        switch (choice) {
            case 1:
                Arrays.sort(products);
                System.out.println("sắp xếp theo mã:");
                break;
            case 2:
                Arrays.sort(products, new PriceDescComparator());
                System.out.println("sắp xếp theo giá giảm dần:");
                break;
            case 3:
                Arrays.sort(products, new Comparator<Product>() {
                    @Override
                    public int compare(Product left, Product right) {
                        return Integer.compare(left.getQuantity(), right.getQuantity());
                    }
                });
                System.out.println("sắp xếp theo số lượng tồn tăng dần:");
                break;
            case 0:
                return;
            default:
                System.out.println("Lựa chọn không hợp lệ");
                return;
        }

        LocalDate today = LocalDate.now();
        for (Product product : products) {
            System.out.println(product.toString(today));
        }
    }

    // Lab 2 - bài 2 - (b) Chuẩn hóa mã bằng strip().toUpperCase(Locale.ROOT), kiểm
    // tra `^[FCE][0-9]{2}$` trước khi tạo Product; kiểm tra trùng trên mã
    // canonical; từ chối tồn âm, giá ≤ 0, mã sai hoặc mảng đầy mà không thay đổi
    // kho.
    // thêm sp
    private void addProduct(Scanner sc) {
        String code = this.inputCode(sc);
        String name = this.inputName(sc);
        int quantity = this.inputQty(sc);
        BigDecimal unitPrice = this.inputPrice(sc);

        Product product;
        switch (code.charAt(0)) {
            case 'F' -> {
                LocalDate manufactureDate = this.inputDate(sc, "nhập ngày sản xuất (dd/MM/uuuu): ");
                LocalDate expiryDate = this.inputDate(sc, "nhập hạn dùng (dd/MM/uuuu): ");
                product = new Food(code, name, quantity, unitPrice, manufactureDate, expiryDate, "Chưa nhập");
            }
            case 'C' -> {
                LocalDate importDate = this.inputDate(sc, "nhập ngày nhập kho (dd/MM/uuuu): ");
                product = new Crockery(code, name, quantity, unitPrice, "Chưa nhập", importDate);
            }
            case 'E' -> product = new Electronics(code, name, quantity, unitPrice, 12, new BigDecimal("1.5"));
            default -> throw new IllegalArgumentException("code không hợp lệ");
        }

        if (this.productRepository.add(product)) {
            System.out.println("Đã thêm hàng " + code + ".");
        } else {
            System.out.println("Mã " + code + " đã tồn tại");
        }
    }

    // Nhập code
    private String inputCode(Scanner sc) {
        while (true) {
            System.out.print("nhập code: ");
            String code;

            try {
                code = ProductCodes.normalize(sc.nextLine());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            } catch (Exception e) {
                System.out.println("code không hợp lệ");
                continue;
            }

            // nếu ko có thì return, nếu có thì báo lỗi
            if (this.productRepository.findByCode(code) == null) {
                return code;
            } else {
                System.out.println("code \"" + code + "\" đã tồn tại");
            }
        }
    }

    // Nhập tên
    private String inputName(Scanner sc) {
        while (true) {
            System.out.print("nhập tên sp: ");
            String name = sc.nextLine();

            if (name.isBlank()) {
                System.out.println("tên không được để trống");
                continue;
            }

            return name;
        }

    }

    // Nhập số lượng
    private int inputQty(Scanner sc) {
        return this.readInt(sc, "nhập số lượng: ", 0, Integer.MAX_VALUE);
    }

    // Nhập giá
    private BigDecimal inputPrice(Scanner sc) {
        while (true) {
            System.out.print("nhập giá: ");
            String input = sc.nextLine();

            BigDecimal unitPrice;
            try {
                unitPrice = new BigDecimal(input.strip());
            } catch (NumberFormatException e) {
                System.out.println("giá không hợp lệ");
                continue;
            }

            try {
                ProductCodes.validateUnitPrice(unitPrice);
                return unitPrice;

            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("giá không hợp lệ");
            }
        }
    }

    // Lab 2 - bài 2 - (c) findByCode chuẩn hóa đầu vào, trả Product khi tìm thấy,
    // null khi mã hợp lệ chưa có. Mã sai định dạng phải báo lỗi, không nhập vào
    // kho.
    private Product findByCode(Scanner sc) {
        String code;

        // nhập code
        while (true) {
            System.out.print("nhập code: ");

            try {
                code = ProductCodes.normalize(sc.nextLine());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
                continue;
            } catch (Exception e) {
                System.out.println("code không hợp lệ");
                continue;
            }
        }

        // Tìm sản phẩm trong repository
        return this.productRepository.findByCode(code);
    }

    // Tìm sản phẩm theo code
    private Product findByCode(String code) {
        return this.productRepository.findByCode(code);
    }

    // Lab 2 - bài 3 - (a) Duyệt mảng, continue bỏ qua hàng tồn 0 khi in danh sách
    // còn hàng.
    // Báo cáo tồn kho
    private void reportInventory() {
        System.out.println("Báo cáo tồn kho:");
        int totalQty = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        int lowStockCount = 0;

        for (Product product : this.productRepository.toArray()) {

            // Lab 2 - bài 3 - (b) Tổng số lượng dùng int/long; tổng giá trị dùng BigDecimal
            // total = BigDecimal.ZERO rồi total = total.add(p.inventoryValue()); sắp hết là
            // 0 < tồn < 10.
            int qty = product.getQuantity();

            totalQty += qty;
            totalValue = totalValue.add(product.inventoryValue()); // giá x số lượng

            if (qty > 0 && qty < 10) { // đk của sắp hết hàng
                lowStockCount++;
            }

            if (qty == 0) { // ko lấy sp qty = 0
                continue;
            }

            // Lab 2 - bài 3 - (c) Biểu đồ mỗi `*` ứng với 5 đơn vị (chia nguyên).
            int starCount = qty / 5;
            System.out.println(product.getCode() + ": " + "*".repeat(starCount));
        }

        System.out.println("Tổng số lượng: " + totalQty);
        System.out.println("Tổng giá trị: " + totalValue.toPlainString());
        System.out.println("Sắp hết hàng: " + lowStockCount);
    }

    // Lab 2 - bài 4 - (c) thêm chức năng 5 "Báo cáo VAT"
    private void reportVat() {
        System.out.println("Báo cáo VAT:");
        BigDecimal totalVat = BigDecimal.ZERO;

        for (Product product : this.productRepository.toArray()) {
            BigDecimal amount = product.inventoryValue(); // giá x số lượng
            BigDecimal vat = product.vatAmount();
            totalVat = totalVat.add(vat);

            System.out.println(product.getName() + " | Thành tiền: " + amount.toPlainString() + " | Tiền VAT: "
                    + vat.toPlainString());
        }

        System.out.println("Tổng VAT: " + totalVat.toPlainString());
    }

    // Lab 2 - bài 5 - (d) thêm chức năng 6 in mức bán từng hàng với
    // LocalDate.now(); dùng readInt(sc, prompt, min, max) cho lựa chọn/số lượng
    // nguyên; đơn giá dùng hàm đọc BigDecimal từ chuỗi và bắt
    // NumberFormatException, không dùng readInt cho tiền.
    private int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().strip();
            int value;

            try {
                value = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' không phải số nguyên");
                continue;
            } catch (Exception e) {
                System.out.println("giá trị không hợp lệ");
                continue;
            }

            if (value < min || value > max) {
                System.out.println("chỉ được nhập từ " + min + " đến " + max + ".");
                continue;
            }

            return value;
        }
    }

    private void reportSales() {
        LocalDate today = LocalDate.now();
        System.out.println("Báo cáo mức bán (" + ConsoleDateFormats.format(today) + "): ");

        // Lab 5 - bài 2 - (c) thêm mục menu "Báo cáo mức bán" duyệt mảng dưới kiểu
        // SaleEvaluable[];
        // Nếu khởi tạo bằng SaleEvaluable!!
        for (Product product : this.productRepository.toArray()) {

            // SaleEvaluable -> Product -> Food, Crockery, Electronics
            String salesLevel = ((SaleEvaluable) product).evaluateSale(today);
            System.out.println(product.toString(today) + " | Mức bán: " + salesLevel);
        }
    }

    private LocalDate inputDate(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().strip();

            try {
                return LocalDate.parse(input, ConsoleDateFormats.CONSOLE_DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ: " + input);
            }
        }
    }
}

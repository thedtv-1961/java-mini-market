package com.minimarket.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.minimarket.ConsoleDateFormats;
import com.minimarket.comparator.PriceDescComparator;
import com.minimarket.exception.DuplicateCodeException;
import com.minimarket.exception.InvalidProductException;
import com.minimarket.exception.MiniMarketException;
import com.minimarket.model.Product;
import com.minimarket.model.Food;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.ProductCodes;
import com.minimarket.model.SaleEvaluable;
import com.minimarket.repository.ProductRepository;
import com.minimarket.repository.Repository;
import com.minimarket.service.ProductService;
import com.minimarket.service.ParallelStockReports;
import com.minimarket.utils.CollectionUtils;

public class ConsoleMenu {
    // private final ProductRepository productRepository;

    // public ConsoleMenu(ProductRepository productRepository) {
    // this.productRepository = productRepository;
    // }

    // Lab 6 - bài 4 - (b) cho Product implements Identifiable; ConsoleMenu nhận
    // Repository<Product>, xóa ProductRepository cũ;
    private final Repository<Product> productRepository;

    // Lab 8 - bài 2 - (c) menu bắt DuplicateCodeException và MiniMarketException
    // riêng, in thông báo phù hợp.
    private final ProductService productService;
    private final ParallelStockReports parallelStockReports;

    // Lab 8 - bài 1 - (a) viết readInt(String prompt) và readDate(String prompt)
    // lặp lại đến khi nhập đúng, bắt NumberFormatException, DateTimeParseException;
    private Scanner inputScanner;

    public ConsoleMenu(Repository<Product> productRepository) {
        this.productRepository = productRepository;
        this.productService = new ProductService(productRepository);
        this.parallelStockReports = new ParallelStockReports(productRepository);
    }

    public void run() {
        // Lab 2 - bài 1 - (c) viết menu do-while
        Scanner sc = new Scanner(System.in);
        this.inputScanner = sc;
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
                    8. Lọc hàng
                    9. Thống kê
                    10. Cập nhật số lượng tồn
                    11. Xuất 3 báo cáo song song
                    0. Thoát""");
            choice = this.readInt("Chọn: ", 0, 11);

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
                case 8:
                    this.filterProducts(sc);
                    break;
                case 9:
                    this.reportStatistics();
                    break;
                case 10:
                    this.updateQuantity(sc);
                    break;
                case 11:
                    this.printReportsInParallel();
                    break;
                case 0:
                    System.out.println("Tạm biệt!");
                    break;
                default:
                    System.out.println("Lựa chọn không hợp lệ");
            }
        } while (choice != 0);
    }

    private void printReportsInParallel() {
        try {
            this.parallelStockReports.printReports();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Đã bị ngắt khi chờ các báo cáo hoàn tất.");
        }
    }

    // set acceptingChanges = false
    public void stopAcceptingChanges() {
        this.productService.stopAcceptingChanges();
    }

    // Hiển thị toàn bộ danh sách
    private void listProducts() {
        LocalDate today = LocalDate.now();

        for (Product product : this.productRepository.getAll()) {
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
        int choice = this.readInt("Sắp xếp theo: ", 0, 3);
        List<Product> products = this.productRepository.getAll();

        switch (choice) {
            case 1:
                products.sort(Comparator.naturalOrder());
                System.out.println("sắp xếp theo mã:");
                break;
            case 2:
                // Lab 6 - bài 3 - (a) thay PriceDescComparator và comparator lớp vô danh của
                // Bài 5 bằng Comparator.comparing... với method reference;
                // products.sort(new PriceDescComparator());

                products.sort(Comparator.comparing(Product::getUnitPrice).reversed());
                System.out.println("sắp xếp theo giá giảm dần:");
                break;
            case 3:
                // Lab 6 - bài 3 - (a) thay PriceDescComparator và comparator lớp vô danh của
                // Bài 5 bằng Comparator.comparing... với method reference;
                // products.sort(new Comparator<Product>() {
                // @Override
                // public int compare(Product left, Product right) {
                // return Integer.compare(left.getQuantity(), right.getQuantity());
                // }
                // });
                products.sort(Comparator.comparing(Product::getQuantity));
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

    // Lab 6 - bài 2 - (c) thêm menu "Lọc hàng" cho chọn sắp hết, hết hạn hoặc điện
    // máy sắp hết (electronics AND lowStock).
    private void filterProducts(Scanner sc) {
        System.out.println("""
                Lọc hàng:
                1. Sắp hết
                2. Hết hạn
                3. Điện máy sắp hết
                0. Quay lại""");
        int choice = this.readInt("Lọc theo: ", 0, 3);

        // Predicate: là một kiểu hàm trong java, nhận vào một giá trị kiểu T và trả về
        // true hoặc false để cho biết giá trị đó có thỏa điều kiện hay không
        Predicate<Product> condition;
        String filterName;
        switch (choice) {
            case 1:
                condition = CollectionUtils.lowStock;
                filterName = "Hàng sắp hết";
                break;
            case 2:
                condition = CollectionUtils.expired;
                filterName = "Hàng hết hạn";
                break;
            case 3:
                // kết hợp với nhiều đk khác and or...
                condition = CollectionUtils.electronics.and(CollectionUtils.lowStock);
                filterName = "Điện máy sắp hết";
                break;
            case 0:
                return;
            default:
                System.out.println("Lựa chọn không hợp lệ");
                return;
        }

        List<Product> filteredProducts = CollectionUtils.filter(this.productRepository.getAll(), condition);
        System.out.println(filterName + ":");
        LocalDate today = LocalDate.now();

        for (Product product : filteredProducts) {
            System.out.println(product.toString(today));
        }
    }

    // Lab 2 - bài 2 - (b) Chuẩn hóa mã bằng strip().toUpperCase(Locale.ROOT), kiểm
    // tra `^[FCE][0-9]{2}$` trước khi tạo Product; kiểm tra trùng trên mã
    // canonical; từ chối tồn âm, giá ≤ 0, mã sai hoặc mảng đầy mà không thay đổi
    // kho.
    // thêm sp
    private void addProduct(Scanner sc) {
        try {
            String code = this.inputCode(sc);
            String name = this.inputName(sc);
            int quantity = this.inputQty(sc);
            BigDecimal unitPrice = this.inputPrice(sc);

            Product product;
            switch (code.charAt(0)) {
                case 'F' -> {
                    LocalDate manufactureDate = this.readDate("nhập ngày sản xuất (dd/MM/uuuu): ");
                    LocalDate expiryDate = this.readDate("nhập hạn dùng (dd/MM/uuuu): ");
                    try {
                        product = new Food(code, name, quantity, unitPrice, manufactureDate, expiryDate, "Chưa nhập");
                    } catch (IllegalArgumentException e) {
                        throw new InvalidProductException("Dữ liệu thực phẩm không hợp lệ", e);
                    }
                }
                case 'C' -> {
                    LocalDate importDate = this.readDate("nhập ngày nhập kho (dd/MM/uuuu): ");
                    product = new Crockery(code, name, quantity, unitPrice, "Chưa nhập", importDate);
                }
                case 'E' -> product = new Electronics(code, name, quantity, unitPrice, 12, new BigDecimal("1.5"));
                default -> throw new IllegalArgumentException("code không hợp lệ");
            }

            this.productService.add(product);
            System.out.println("Đã thêm hàng " + code + ".");
        } catch (DuplicateCodeException e) {
            System.out.println("Lỗi: " + e.getMessage());
        } catch (MiniMarketException e) {
            System.out.println("Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }

    // Lab 8 - bài 3 - (b) Luồng gọi menu → ProductService → Product, service chuyển
    // lỗi sang nghiệp vụ khi cần nhưng không nuốt lỗi; menu hiển thị thông báo.
    private void updateQuantity(Scanner sc) {
        String code = this.inputCode(sc);
        int delta = this.readInt("Nhập số lượng cần thay đổi (âm để xuất): ");

        try {
            this.productService.updateQuantity(code, delta);
            System.out.println("Đã cập nhật số lượng tồn cho " + code + ".");
        } catch (MiniMarketException e) {
            System.out.println("Không thể cập nhật số lượng tồn: " + e.getMessage());
        } finally {
            // Lab 8 - bài 3 - (c) finally ở menu in [menu] hoàn tất thao tác cập nhật; xác
            // nhận tồn kho không đổi khi lỗi.
            System.out.println("[menu] hoàn tất thao tác cập nhật");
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

            return code;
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
        return this.readInt("nhập số lượng: ", 0, Integer.MAX_VALUE);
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
        // return this.productRepository.findByCode(code);

        // Lab 6 - bài 4 - (b) cho Product implements Identifiable; ConsoleMenu nhận
        // Repository<Product>, xóa ProductRepository cũ;
        return this.productRepository.findById(code);
    }

    // // Tìm sản phẩm theo code
    // private Product findByCode(String code) {
    // return this.productRepository.findByCode(code);
    // }

    // Lab 2 - bài 3 - (a) Duyệt mảng, continue bỏ qua hàng tồn 0 khi in danh sách
    // còn hàng.
    // Báo cáo tồn kho
    private void reportInventory() {
        System.out.println("Báo cáo tồn kho:");
        int totalQty = 0;
        BigDecimal totalValue = BigDecimal.ZERO;
        int lowStockCount = 0;

        for (Product product : this.productRepository.getAll()) {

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

        List<Product> products = this.productRepository.getAll();
        for (Product product : products) {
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
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = this.inputScanner.nextLine().strip();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("'" + input + "' không phải số nguyên");
            }
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            int value = this.readInt(prompt);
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
        for (Product product : this.productRepository.getAll()) {

            // SaleEvaluable -> Product -> Food, Crockery, Electronics
            String salesLevel = ((SaleEvaluable) product).evaluateSale(today);
            System.out.println(product.toString(today) + " | Mức bán: " + salesLevel);
        }
    }

    // Lab 6 - bài 5 - (a) thêm menu "Thống kê" viết hoàn toàn bằng Stream: giá trị
    // tồn theo loại, số hàng theo mức bán, top 3 giá trị tồn, tổng VAT;
    // Lab 6 - bài 5 - (b) dùng groupingBy với TreeMap::new để thứ tự ổn định;
    private void reportStatistics() {
        LocalDate today = LocalDate.now();
        List<Product> products = this.productRepository.getAll();

        // stream là phương thức của collection, nó chuyển sang dạng mà có thể gọi
        // tiếp các phương thức khác để thao tác được với cái data collection, giống
        // QueryBuilder bên laravel
        Map<String, BigDecimal> inventoryValueByType = products.stream()
                .collect(Collectors.groupingBy(
                        // key -> String
                        product -> this.getTypeName(product),
                        TreeMap::new, // chỉ định loại Map dùng để gom nhóm là TreeMap
                        // value -> BigDecimal
                        // grroup -> trong group thì tính tổng tiển của type product
                        Collectors.reducing(BigDecimal.ZERO, Product::inventoryValue, BigDecimal::add)));

        Map<String, Long> productCountBySalesLevel = products.stream()
                .collect(Collectors.groupingBy(
                        product -> product.evaluateSale(today),
                        TreeMap::new,
                        Collectors.counting()));

        List<Product> topThreeProducts = products.stream()
                .sorted(Comparator.comparing(Product::inventoryValue).reversed()
                        .thenComparing(Product::getCode))
                .limit(3) // giống QueryBuilder bên laravel
                .toList();

        BigDecimal totalVat = products.stream()
                .map(Product::vatAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Thống kê tồn kho:");
        System.out.println("Giá trị tồn theo loại: " + inventoryValueByType);
        System.out.println("Số hàng theo mức bán: " + productCountBySalesLevel);
        System.out.println("Top 3 giá trị tồn: " + topThreeProducts.stream()
                .map(Product::getCode)
                .collect(Collectors.joining(", ")));
        System.out.println("Tổng VAT: " + totalVat.toPlainString());
    }

    private String getTypeName(Product product) {
        return switch (product.getType()) {
            case FOOD -> "Food";
            case CROCKERY -> "Crockery";
            case ELECTRONICS -> "Electronics";
        };
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = this.inputScanner.nextLine().strip();

            try {
                return LocalDate.parse(input, ConsoleDateFormats.CONSOLE_DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Ngày không hợp lệ: " + input);
            }
        }
    }
}

package com.minimarket.io;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.minimarket.exception.InvalidProductException;
import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;
import com.minimarket.model.ProductType;
import com.minimarket.repository.Repository;

// Lab 8 - bài 4 - (a) Cài CsvFiles.exportProducts/importProducts theo cùng contract 8 cột, đủ 3 loại; import staging trước khi thay kho bằng replaceAllValidated. 
public final class CsvFiles {
    private static final String HEADER = "type,code,name,quantity,unitPrice,extra1,extra2,extra3";

    public static void exportProducts(Path file, List<Product> products) {
        Objects.requireNonNull(file, "file không được null");
        Objects.requireNonNull(products, "products không được null");

        // Lab 8 - bài 4 - (d) Giả lập lỗi ghi hoặc di chuyển file, kiểm tra file đích
        // cũ còn nguyên.
        // tạo file tạm -> ghi ra file -> xóa file tạm
        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        Path temporaryFile = null;

        try {
            temporaryFile = Files.createTempFile(parent, "products-", ".tmp");

            try (BufferedWriter writer = Files.newBufferedWriter(temporaryFile, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();

                for (Product product : products) {
                    Objects.requireNonNull(product, "product không được null");
                    writer.write(toCsvLine(product));
                    writer.newLine();
                }
            }

            try {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                throw new IOException("không hỗ trợ di chuyển file");
            }
        } catch (IOException | RuntimeException e) {
            throw new InvalidProductException("Không thể xuất file CSV: " + file, e);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // lỗi bỏ qua
                }
            }
        }
    }

    public static void importProducts(Path file, Repository<Product> productRepository) {
        Objects.requireNonNull(file, "file không được null");
        Objects.requireNonNull(productRepository, "productRepository không được null");
        List<Product> stagedProducts = new ArrayList<>();

        // BufferedReader là dùng để đọc dữ liệu dạng text từ 1 file
        // trong này có readLine() để đọc theo dòng
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();

            if (!HEADER.equals(header)) {
                throw new InvalidProductException("Header CSV không hợp lệ; cần đúng 8 cột: " + HEADER);
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                stagedProducts.add(parseProductLine(line, lineNumber));
            }
        } catch (InvalidProductException e) {
            throw e;
        } catch (IOException e) {
            throw new InvalidProductException("Không thể đọc file CSV: " + file, e);
        }

        try {
            productRepository.replaceAllValidated(stagedProducts);
        } catch (RuntimeException e) {
            throw new InvalidProductException("Không thể thay dữ liệu kho từ file CSV", e);
        }
    }

    // Lab 8 - bài 4 - (e) Mở rộng: file 10 dòng với 3 lỗi, inspectProducts trả 7
    // accepted và 3 ImportError trước khi người dùng chọn nhập phần đúng.
    // InspectionResult<Product, Eror>
    public static InspectionResult inspectProducts(Path file) {
        Objects.requireNonNull(file, "file không được null");
        List<Product> acceptedProducts = new ArrayList<>();
        List<ImportError> importErrors = new ArrayList<>();
        Set<String> productCodes = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (!HEADER.equals(header)) {
                throw new InvalidProductException("Header CSV không hợp lệ; cần đúng 8 cột: " + HEADER);
            }

            String line;
            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                try {
                    Product product = parseProductLine(line, lineNumber);
                    if (!productCodes.add(product.getCode())) {
                        throw invalidLine(lineNumber, "mã sản phẩm bị trùng sau chuẩn hóa: " + product.getCode(),
                                new IllegalArgumentException("Mã sản phẩm trùng: " + product.getCode()));
                    }
                    acceptedProducts.add(product);
                } catch (InvalidProductException e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    importErrors.add(new ImportError(lineNumber, e.getMessage(), cause));
                }
            }
        } catch (InvalidProductException e) {
            throw e;
        } catch (IOException e) {
            throw new InvalidProductException("Không thể đọc file CSV: " + file, e);
        }

        return new InspectionResult(acceptedProducts, importErrors);
    }

    // convert Product to CSV line
    private static String toCsvLine(Product product) {
        String type;
        String extra1;
        String extra2;
        String extra3 = "";

        if (product instanceof Food food) {
            type = ProductType.FOOD.name();
            extra1 = food.getManufactureDate().toString();
            extra2 = food.getExpiryDate().toString();
            extra3 = food.getSupplier();
        } else if (product instanceof Crockery crockery) {
            type = ProductType.CROCKERY.name();
            extra1 = crockery.getManufacturer();
            extra2 = crockery.getImportDate().toString();
        } else if (product instanceof Electronics electronics) {
            type = ProductType.ELECTRONICS.name();
            extra1 = Integer.toString(electronics.getWarrantyMonths());
            extra2 = electronics.getPowerInKilowatts().toPlainString();
        } else {
            throw new InvalidProductException("Loại sản phẩm không được hỗ trợ: " + product.getClass().getName());
        }

        return String.join(",", validateField(type), validateField(product.getCode()),
                validateField(product.getName()), Integer.toString(product.getQuantity()),
                product.getUnitPrice().toPlainString(), validateField(extra1), validateField(extra2),
                validateField(extra3));
    }

    // Lab 8 - bài 5 - (a) Dùng parser 8 cột parseProductLine, giữ cause cho lỗi
    // parse và lỗi invariant của constructor;
    // convert sang Product
    private static Product parseProductLine(String line, int lineNumber) {
        if (line.indexOf('"') >= 0) {
            throw invalidLine(lineNumber, "trường chứa dấu nháy kép không được hỗ trợ", null);
        }

        String[] columns = line.split(",", -1);
        if (columns.length != 8) {
            throw invalidLine(lineNumber, "cần đúng 8 cột nhưng nhận được " + columns.length, null);
        }

        try {
            String type = columns[0];
            String code = columns[1];
            String name = columns[2];
            int quantity = Integer.parseInt(columns[3]);
            BigDecimal unitPrice = new BigDecimal(columns[4]);

            return switch (type) {
                case "FOOD" -> new Food(code, name, quantity, unitPrice,
                        LocalDate.parse(columns[5]), LocalDate.parse(columns[6]), columns[7]);
                case "CROCKERY" -> new Crockery(code, name, quantity, unitPrice,
                        columns[5], LocalDate.parse(columns[6]));
                case "ELECTRONICS" -> new Electronics(code, name, quantity, unitPrice,
                        Integer.parseInt(columns[5]), new BigDecimal(columns[6]));
                default -> throw new IllegalArgumentException("type không hợp lệ: " + type);
            };
        } catch (DateTimeParseException | IllegalArgumentException e) {
            throw invalidLine(lineNumber, "dữ liệu sản phẩm không hợp lệ", e);
        }
    }

    // nội dung trong 1 cell không được có những kí tự này `, " \n`
    private static String validateField(String value) {
        if (value == null || value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new InvalidProductException("CSV không hỗ trợ dấu phẩy, dấu nháy kép hoặc xuống dòng trong trường");
        }
        return value;
    }

    private static InvalidProductException invalidLine(int lineNumber, String message, Throwable cause) {
        String fullMessage = "Lỗi CSV dòng " + lineNumber + ": " + message;
        if (cause == null) {
            return new InvalidProductException(fullMessage);
        }
        return new InvalidProductException(fullMessage, cause);
    }

    public record ImportError(int lineNumber, String message, Throwable cause) {
    }

    public record InspectionResult(List<Product> accepted, List<ImportError> errors) {
        public InspectionResult {
            accepted = List.copyOf(accepted);
            errors = List.copyOf(errors);
        }
    }
}

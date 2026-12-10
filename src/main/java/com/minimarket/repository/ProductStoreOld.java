package com.minimarket.repository;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

import com.minimarket.model.Product;
import com.minimarket.model.ProductCodes;
import com.minimarket.comparator.PriceDescComparator;

// Lab 3 - bài 1 - (a) Tạo ProductStore với Product[] items = new Product[100] và count.
// Lab 3 - bài 4 - (a) đổi sức chứa ban đầu thành 4 và mở rộng gấp đôi bằng Arrays.copyOf khi đầy;
public class ProductStoreOld {
    private Product[] items = new Product[4];
    private int count;

    // Lab 3 - bài 1 - (b) indexOf chuẩn hóa mã đầu vào bằng ProductCodes.normalize,
    // so với mã canonical trong Product
    public int indexOf(String code) {
        String canonicalCode = ProductCodes.normalize(code);

        for (int i = 0; i < this.count; i++) {
            if (this.items[i].getCode().equals(canonicalCode)) {
                return i;
            }
        }

        return -1;
    }

    // Lab 3 - bài 2 - (c) Repository gọi normalize cho input tìm/xóa; add nhận
    // Product đã hợp lệ, không sửa code và không thêm setCode.
    public boolean remove(String code) {
        int index = this.indexOf(code);
        if (index < 0) {
            return false;
        }

        // Lab 3 - bài 4 - (b) viết remove(code) dịch mảng bằng System.arraycopy, giảm
        // count, gán null ô cuối;
        int itemsAfterIndex = this.count - index - 1;

        // mảng nguồn
        // nguồn vị trí bắt đầu
        // mẳng đích
        // đích vị trí bắt đầu
        // số phần tử
        System.arraycopy(this.items, index + 1, this.items, index, itemsAfterIndex); // cái này cũng là shallow copy
        this.count--;
        this.items[this.count] = null;
        return true;
    }

    // Lab 3 - bài 4 - (b) viết remove(code) dịch mảng bằng System.arraycopy, giảm
    // count, gán null ô cuối;
    public boolean deleteByCode(String code) {
        return this.remove(code);
    }

    // Lab 3 - bài 2 - (d) findByName dùng Locale.ROOT khi đổi chữ thường; in bảng
    // bằng StringBuilder. Viết test null/rỗng/F1 và trùng " f01 "/"F01".
    public Product[] findByName(String name) {
        // Locale.ROOT: ko phụ thuộc vào setting của máy
        String normalizedName = ProductCodes.normalizeName(name).toLowerCase(Locale.ROOT);
        Product[] matches = new Product[this.count];
        int matchCount = 0;

        for (int i = 0; i < this.count; i++) {
            String productName = ProductCodes.normalizeName(this.items[i].getName()).toLowerCase(Locale.ROOT);
            // mấu chốt là sử dụng hàm `contains`
            if (productName.contains(normalizedName)) {
                matches[matchCount] = this.items[i];
                matchCount++;
            }
        }

        return Arrays.copyOf(matches, matchCount);
    }

    // Lab 3 - bài 1 - (b) add trả false khi trùng/đầy
    public boolean add(Product product) {
        if (this.indexOf(product.getCode()) >= 0) {
            return false;
        }

        // Lab 3 - bài 4 - (a) đổi sức chứa ban đầu thành 4 và mở rộng gấp đôi bằng
        // Arrays.copyOf khi đầy;
        if (this.count == this.items.length) {
            this.items = Arrays.copyOf(this.items, this.items.length * 2);
        }

        this.items[this.count] = product;
        this.count++;
        return true;
    }

    // Lab 3 - bài 1 - (c) printAll duyệt 0..count-1. BẮT BUỘC thêm public Product[]
    // toArray() { return Arrays.copyOf(items, count); } để Bài 4–5 lấy bản sao phần
    // mảng đang dùng; import java.util.Arrays. Bản sao này vẫn chứa cùng object
    // Product, không phải sao chép sâu.
    public void printAll() {
        int nameWidth = "Tên".length();
        int unitPriceWidth = "Đơn giá".length();
        int inventoryValueWidth = "Giá trị".length();
        for (int i = 0; i < this.count; i++) {
            Product product = this.items[i];
            if (product.getName().length() > nameWidth) {
                nameWidth = product.getName().length();
            }
            if (product.getUnitPrice().toPlainString().length() > unitPriceWidth) {
                unitPriceWidth = product.getUnitPrice().toPlainString().length();
            }
            if (product.inventoryValue().toPlainString().length() > inventoryValueWidth) {
                inventoryValueWidth = product.inventoryValue().toPlainString().length();
            }
        }

        // dùng cái này + format % khi in ra sẽ cho kết quả được cắn chỉnh giữa các text
        // ko bị lệch
        StringBuilder table = new StringBuilder();
        table.append(String.format(Locale.ROOT, "%-5s | %-" + nameWidth + "s | %8s | %"
                + unitPriceWidth + "s | %" + inventoryValueWidth + "s%n",
                "Mã", "Tên", "Số lượng", "Đơn giá", "Giá trị"));

        for (int i = 0; i < this.count; i++) {
            Product product = this.items[i];
            table.append(String.format(Locale.ROOT, "%-5s | %-" + nameWidth + "s | %8d | %"
                    + unitPriceWidth + "s | %" + inventoryValueWidth + "s%n",
                    product.getCode(), product.getName(), product.getQuantity(),
                    product.getUnitPrice().toPlainString(), product.inventoryValue().toPlainString()));
        }

        System.out.print(table);
    }

    // Lab 3 - bài 4 - (c) viết sortByCode() chỉ sắp xếp phần đã dùng và toArray() trả bản sao;
    public void sortByCode() {
        // sort nó ko return mà tác động lên array là param
        // Comparator.comparing(Product::getCode):
        // - so sánh dựa trên code
        // - nó so sánh theo thứ tự như case này là alphabet
        // -> so sánh dựa trên code
        Arrays.sort(this.items, 0, this.count, Comparator.comparing(Product::getCode));
    }

    // Lab 5 - bài 3 - (b) viết lớp PriceDescComparator và một comparator lớp vô danh theo số lượng tồn tăng dần;
    public void sortByPriceDesc() {
        // sắp xếp theo giá
        Arrays.sort(this.items, 0, this.count, new PriceDescComparator());
    }

    public void sortByQuantityAsc() {
        // sắp xếp theo qty
        Arrays.sort(this.items, 0, this.count, new Comparator<Product>() {
            @Override
            public int compare(Product left, Product right) {
                // theo qty
                return Integer.compare(left.getQuantity(), right.getQuantity());
            }
        });
    }

    // Lab 3 - bài 1 - (c) Trả về bản sao phần mảng đang sử dụng
    public Product[] toArray() {
        // đây là shallow copy, nó chỉ copy phần tham chiếu:
        // - chỉ cần sửa 1 thuộc tinnhs của bản copy là product của ProductStore update
        // theo vì đang cùng trỏ đến product
        // - nếu muốn sửa product ở bản copy mà ko ảnh hưởng đến bản gốc thì chỉ coinf
        // cách tạo lại Product rồi gán lại vào 1 mảng mới -> deep copy
        return Arrays.copyOf(items, count);
    }
}

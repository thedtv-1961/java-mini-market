package com.minimarket.demos;

import com.minimarket.model.Product;
import com.minimarket.model.Food;

import java.math.BigDecimal;
import java.time.LocalDate;

// Demo này là nếu truyền kiểu primitive và object và thay đối giá trị/ thuộc tính của object thì ảnh hưởng gì đến giá trị gốc
public class Lab1_Q3_C_IncreaseQuantity {
    public static void main(String[] args) {
        // không làm thay đổi giá trị biến gốc
        double price = 10.0;
        System.out.println("kiểu primitive ban đầu: " + price);
        increase(price);
        System.out.println("kiểu primitive sau khi gọi: " + price);

        // giá trị bị biến đổi
        Product product = new Food("F01", "tên sp", 1, new BigDecimal("10"),
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), "Nhà cung cấp F");
        System.out.println("kiểu object trước khi gọi: " + product.getUnitPrice().toPlainString());
        increase(product);
        System.out.println("kiểu object sau khi gọi: " + product.getUnitPrice().toPlainString());
    }

    private static void increase(double value) {
        value += 5; // ko làm thay đổi giá trị ngoài vì value hiện tại là value của param
    }

    private static void increase(Product p) {
        // giá trị của price sẽ bị đổi do `p` là tham chiếu Product giá trị nào pass vào
        // đây đều sẽ trỏ đến cùng 1 object nên giá trị sẽ bị thay đổi
        p.setUnitPrice(p.getUnitPrice().add(BigDecimal.valueOf(5)));
    }
}

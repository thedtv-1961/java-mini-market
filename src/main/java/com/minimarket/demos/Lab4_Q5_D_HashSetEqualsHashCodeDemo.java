package com.minimarket.demos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.minimarket.model.Crockery;
import com.minimarket.model.Electronics;
import com.minimarket.model.Food;
import com.minimarket.model.Product;

// Lab 4 - bài 5 - (d) HashSet chỉ giữ một Food khi mã đầu vào F01/f01 giống nhau sau khi chuẩn hóa.
public class Lab4_Q5_D_HashSetEqualsHashCodeDemo {
        public static void main(String[] args) {
                LocalDate manufactureDate = LocalDate.of(2026, 10, 1);
                LocalDate expiryDate = LocalDate.of(2026, 12, 20);

                Product foodF01 = new Food("F01", "Sữa tươi", 12, new BigDecimal("32000"),
                                manufactureDate, expiryDate, "Nhà cung cấp A");
                Product foodf01 = new Food("f01", "Sữa tươi", 12, new BigDecimal("32000"),
                                manufactureDate, expiryDate, "Nhà cung cấp A");
                Product crockeryC01 = new Crockery("C01", "Bộ chén", 60, new BigDecimal("45000"),
                                "Nhà sản xuất A", LocalDate.of(2026, 10, 1));
                Product electronicsE01 = new Electronics("E01", "Tủ lạnh", 2, new BigDecimal("1290000"),
                                24, new BigDecimal("1.5"));

                Set<Product> products = new HashSet<>();
                products.add(foodF01);
                products.add(foodf01);
                products.add(crockeryC01);
                products.add(electronicsE01);

                System.out.println("Số object đã thêm: 4");

                // vì Set dựa vào hàm hashCode mà hashCode lại đang dùng code với trước khi tạo
                // sp thì code đã đc normalize nên 2 code `F01` và `f01` giống nhau nên Set dựa
                // vào đó sẽ ko thể tạo dublicate

                // còn nếu bỏ hashCode thì vẫn save đc 2 code `F01` vì lúc này cái hashCode nó
                // được cấp random, nhưng random thì tình cờ vẫn có khả năng 2 cái trùng nhau
                System.out.println("Số phần tử trong HashSet: " + products.size());
        }
}

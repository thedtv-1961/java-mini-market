package com.minimarket.demos;

public class Lab1_Q3_B_AvgStock {
    public static void main(String[] args) {
        int qty1 = 20;
        int qty2 = 10;
        int qty3 = 5;

        // kết quả có chứa phần thập phân, int thì chỉ lưu phần nguyên
        int intAvg = (qty1 + qty2 + qty3) / 3; 

        // - vì intAvg trước đó là kiểu nguyên nên bây giờ chứa lại bằng kiểu double sẽ mất phần thập phân
        // - cho dù 35/3 = 11.67 nhưng 35 là số nguyên nên khi chia nó chỉ lấy ra phần nguyên
        double doubleAvg = intAvg;
        System.out.println("chia nguyên rồi gán cho double: " + doubleAvg); // 11.0

        // cách làm đúng là convert trước và chứa bằng kiểu double
        double doubleCastAvg = (double) (qty1 + qty2 + qty3) / 3;
        System.out.println("ép sang double trước khi chia: " + doubleCastAvg); // 11.666666666666666
    }
}

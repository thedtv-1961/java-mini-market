package com.minimarket.demos;

// Lab 7 - bài 2 - (a) Dùng StockCounter độc lập ở 2.5, tồn ban đầu 0; 2 luồng mỗi luồng addStock(1) 10.000 lần, join trước khi đọc tổng. 
// bộ đếm tồn kho dùng chung giữa nhiều luồng.
public class StockCounter {
    private int stock;

    public StockCounter() {
        this.stock = 0;
    }

    public synchronized void addStock(int amount) {
        // Lab 7 - bài 2 - (d) Test addStock(-1/0) và tràn int không thay đổi trạng thái.
        if (amount <= 0) {
            throw new IllegalArgumentException("Số lượng nhập phải lớn hơn 0.");
        }

        int newStock = Math.addExact(stock, amount);
        stock = newStock;
    }

    // Lab 7 - bài 2 - (a) Dùng StockCounter.removeStock kiểm tra amount>0 và check–subtract trong cùng vùng khóa. 
    public synchronized void removeStock(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Số lượng xuất phải lớn hơn 0.");
        }

        if (amount > stock) {
            throw new IllegalStateException("Không đủ hàng trong kho.");
        }

        stock -= amount;
    }

    public synchronized int getStock() {
        return stock;
    }
}

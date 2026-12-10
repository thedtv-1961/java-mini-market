package com.minimarket.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;

// Lab 5 - bài 1 - (a) Tạo Taxable theo 2.5, toàn bộ tiền/thuế suất BigDecimal. 
public interface Taxable {
    // product gọi inventoryValue() -> giá x SL
    BigDecimal taxableValue();

    BigDecimal vatRate();

    // trong interface thì để implement 1 hàm dùng default
    // (giá x SL) x %
    default BigDecimal vatAmount() {
        return taxableValue().multiply(vatRate()).setScale(0, RoundingMode.HALF_UP);
    }

    // Lab 6 - bài 5 - (c) dùng Taxable.totalVat đã chuyển sang Collection từ bài cơ
    // bản; đối chiếu kết quả Stream với vòng lặp bằng test BigDecimal.compareTo.
    static BigDecimal totalVat(Collection<? extends Taxable> taxableItems) {
        Objects.requireNonNull(taxableItems, "taxableItems không được null");

        BigDecimal totalVat = BigDecimal.ZERO;
        for (Taxable taxableItem : taxableItems) {
            totalVat = totalVat.add(taxableItem.vatAmount());
        }

        return totalVat;
    }
}

package com.polycoffee.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Bảng bill_details. unitPrice và discount là giá trị tại thời điểm bán. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillDetail {
    private Long id;
    private Long billId;
    private Integer drinkId;
    private long unitPrice;
    private double discount;
    private int quantity;

    public long getAmount() {
        return Math.round(unitPrice * (1 - discount) * quantity);
    }
}

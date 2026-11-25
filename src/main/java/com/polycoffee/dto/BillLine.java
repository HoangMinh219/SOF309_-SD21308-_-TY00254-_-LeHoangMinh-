package com.polycoffee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một dòng chi tiết hóa đơn kèm tên đồ uống. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillLine {
    private Integer drinkId;
    private String drinkName;
    private long unitPrice;
    private double discount;
    private int quantity;

    public long getAmount() {
        return Math.round(unitPrice * (1 - discount) * quantity);
    }
}

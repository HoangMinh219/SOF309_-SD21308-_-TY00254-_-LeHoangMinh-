package com.polycoffee.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Bảng drinks. discount là tỉ lệ giảm từ 0 đến 1 (0.1 = giảm 10%). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Drink {
    private Integer id;
    private String name;
    private String image;
    private long unitPrice;
    private double discount;
    private boolean available;
    private Integer categoryId;

    /** Giá sau giảm, làm tròn đến đồng. */
    public long getFinalPrice() {
        return Math.round(unitPrice * (1 - discount));
    }
}

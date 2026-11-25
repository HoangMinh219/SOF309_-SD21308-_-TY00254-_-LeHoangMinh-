package com.polycoffee.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Thống kê đồ uống bán chạy. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopDrink {
    private Integer drinkId;
    private String drinkName;
    private long quantity;
    private long revenue;
}

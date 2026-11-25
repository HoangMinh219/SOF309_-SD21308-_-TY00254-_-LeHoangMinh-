package com.polycoffee.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Doanh thu của một ngày. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevenuePoint {
    private LocalDate date;
    private int billCount;
    private long revenue;
}

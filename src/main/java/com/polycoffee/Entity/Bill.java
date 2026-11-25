package com.polycoffee.Entity;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Bảng bills. status: 0 = đang xử lý, 1 = đã thanh toán, 2 = đã hủy (xem BillStatus). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bill {
    private Long id;
    private Integer userId;
    private LocalDateTime createdAt;
    private LocalDateTime checkoutAt;
    private int status;
}

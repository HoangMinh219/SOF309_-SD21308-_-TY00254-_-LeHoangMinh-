package com.polycoffee.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Một dòng trong danh sách hóa đơn: kèm tên nhân viên và tổng tiền. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillSummary {
    private Long id;
    private Integer userId;
    private String staffName;
    private LocalDateTime createdAt;
    private LocalDateTime checkoutAt;
    private int status;
    private long total;
}

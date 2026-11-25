package com.polycoffee.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Hóa đơn đầy đủ để hiển thị: thông tin chung, các dòng và tổng tiền. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillView {
    private BillSummary bill;
    private List<BillLine> lines;

    public long getTotal() {
        return lines == null ? 0 : lines.stream().mapToLong(BillLine::getAmount).sum();
    }
}

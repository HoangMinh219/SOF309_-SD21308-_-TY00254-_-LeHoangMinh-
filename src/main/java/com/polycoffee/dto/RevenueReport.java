package com.polycoffee.dto;

import java.util.List;

/** Báo cáo doanh thu theo ngày, đã bù các ngày không có đơn bằng 0 để vẽ biểu đồ liên tục. */
public class RevenueReport {
    private final List<RevenuePoint> points;

    public RevenueReport(List<RevenuePoint> points) {
        this.points = points;
    }

    public List<RevenuePoint> getPoints() { return points; }

    public long getTotalRevenue() {
        return points.stream().mapToLong(RevenuePoint::getRevenue).sum();
    }

    public int getTotalBills() {
        return points.stream().mapToInt(RevenuePoint::getBillCount).sum();
    }

    public long getMaxRevenue() {
        return points.stream().mapToLong(RevenuePoint::getRevenue).max().orElse(0);
    }
}

package com.polycoffee.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.StatsDAO;
import com.polycoffee.dto.RevenuePoint;
import com.polycoffee.dto.RevenueReport;
import com.polycoffee.service.StatsService;

/** TC_STATS_05: doanh thu bù các ngày không có đơn bằng 0 để biểu đồ liên tục. */
class TC_STATS_05_RevenueFillsMissingDaysTest {

    @Test
    @DisplayName("TC_STATS_05: DAO chỉ trả 2 ngày -> report có 5 điểm, tổng 150000, 3 hóa đơn, max 100000")
    void missingDaysFilledWithZero() {
        StatsDAO statsDAO = mock(StatsDAO.class);
        LocalDate from = LocalDate.of(2026, 11, 1);
        LocalDate to = LocalDate.of(2026, 11, 5);
        when(statsDAO.revenueByDay(from, to)).thenReturn(List.of(
                new RevenuePoint(LocalDate.of(2026, 11, 2), 2, 100_000),
                new RevenuePoint(LocalDate.of(2026, 11, 4), 1, 50_000)));
        StatsService service = new StatsService(statsDAO);

        RevenueReport report = service.revenue(from, to);

        verify(statsDAO).revenueByDay(from, to);
        List<RevenuePoint> points = report.getPoints();
        assertEquals(5, points.size());
        long[] expectedRevenue = {0, 100_000, 0, 50_000, 0};
        int[] expectedBills = {0, 2, 0, 1, 0};
        for (int i = 0; i < 5; i++) {
            assertEquals(from.plusDays(i), points.get(i).getDate());
            assertEquals(expectedRevenue[i], points.get(i).getRevenue());
            assertEquals(expectedBills[i], points.get(i).getBillCount());
        }
        assertEquals(150_000, report.getTotalRevenue());
        assertEquals(3, report.getTotalBills());
        assertEquals(100_000, report.getMaxRevenue());
    }
}

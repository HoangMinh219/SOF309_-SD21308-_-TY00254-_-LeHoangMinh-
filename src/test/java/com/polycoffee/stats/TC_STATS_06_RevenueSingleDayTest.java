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
import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.dto.RevenuePoint;
import com.polycoffee.dto.RevenueReport;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_06: doanh thu với from = to (biên một ngày) và DAO trả danh sách rỗng. */
class TC_STATS_06_RevenueSingleDayTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 10);

    @Test
    @DisplayName("TC_STATS_06: service revenue(from=to) với DAO rỗng -> đúng 1 điểm doanh thu 0, tổng 0")
    void serviceReturnsSingleZeroPoint() {
        StatsDAO statsDAO = mock(StatsDAO.class);
        when(statsDAO.revenueByDay(DAY, DAY)).thenReturn(List.of());
        StatsService service = new StatsService(statsDAO);

        RevenueReport report = service.revenue(DAY, DAY);

        verify(statsDAO).revenueByDay(DAY, DAY);
        assertEquals(1, report.getPoints().size());
        RevenuePoint point = report.getPoints().get(0);
        assertEquals(DAY, point.getDate());
        assertEquals(0, point.getRevenue());
        assertEquals(0, point.getBillCount());
        assertEquals(0, report.getTotalRevenue());
        assertEquals(0, report.getTotalBills());
        assertEquals(0, report.getMaxRevenue());
    }

    @Test
    @DisplayName("TC_STATS_06: controller GET /manager/stats/revenue?from=to=2026-11-10 -> attribute report, forward revenue.jsp")
    void controllerSetsReportAndForwards() throws Exception {
        StatsService statsService = mock(StatsService.class);
        RevenueReport report = new RevenueReport(List.of(new RevenuePoint(DAY, 0, 0)));
        when(statsService.revenue(DAY, DAY)).thenReturn(report);
        Web web = Web.get("/manager/stats/revenue", "from", "2026-11-10", "to", "2026-11-10")
                .loginAs(Web.manager());

        web.run(new StatsController(statsService));

        verify(statsService).revenue(DAY, DAY);
        assertEquals(report, web.attr("report"));
        assertEquals(DAY, web.attr("from"));
        assertEquals(DAY, web.attr("to"));
        assertEquals("/WEB-INF/views/manager/stats/revenue.jsp", web.forwardedTo());
    }
}

package com.polycoffee.controllers.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.dto.RevenuePoint;
import com.polycoffee.dto.RevenueReport;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_04: thống kê doanh thu với from = to (biên một ngày) -> forward trang biểu đồ doanh thu. */
class TC_STATS_04_RevenueSingleDayControllerTest {

    @Test
    @DisplayName("TC_STATS_04: from = to = 2026-11-10 -> revenue(d, d), đặt attribute report, forward revenue.jsp")
    void singleDayRevenue() throws Exception {
        // Chuẩn bị
        StatsService statsService = mock(StatsService.class);
        LocalDate day = LocalDate.of(2026, 11, 10);
        RevenueReport report = new RevenueReport(List.of(new RevenuePoint(day, 0, 0)));
        when(statsService.revenue(day, day)).thenReturn(report);
        Web web = Web.get("/manager/stats/revenue", "from", "2026-11-10", "to", "2026-11-10")
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new StatsController(statsService));

        // Kiểm tra
        verify(statsService).revenue(day, day);
        assertEquals(report, web.attr("report"));
        assertEquals(0, web.<RevenueReport>attr("report").getTotalRevenue());
        assertEquals("/WEB-INF/views/manager/stats/revenue.jsp", web.forwardedTo());
    }
}

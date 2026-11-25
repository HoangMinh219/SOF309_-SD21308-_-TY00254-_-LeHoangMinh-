package com.polycoffee.controllers.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_02: xem top 5 theo khoảng ngày do người dùng chọn. */
class TC_STATS_02_TopDrinksCustomRangeControllerTest {

    @Test
    @DisplayName("TC_STATS_02: from=2026-11-01, to=2026-11-30 -> topDrinks đúng khoảng ngày đó")
    void customRangeIsPassedToService() throws Exception {
        // Chuẩn bị
        StatsService statsService = mock(StatsService.class);
        Web web = Web.get("/manager/stats/top-drinks", "from", "2026-11-01", "to", "2026-11-30")
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new StatsController(statsService));

        // Kiểm tra
        verify(statsService).topDrinks(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));
        assertEquals(LocalDate.of(2026, 11, 1), web.attr("from"));
        assertEquals(LocalDate.of(2026, 11, 30), web.attr("to"));
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

package com.polycoffee.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_02: top 5 đồ uống với khoảng thời gian from/to do người dùng chọn. */
class TC_STATS_02_TopDrinksCustomRangeTest {

    @Test
    @DisplayName("TC_STATS_02: from=2026-11-01, to=2026-11-30 -> topDrinks gọi đúng tham số")
    void customRangePassedToService() throws Exception {
        StatsService statsService = mock(StatsService.class);
        Web web = Web.get("/manager/stats/top-drinks", "from", "2026-11-01", "to", "2026-11-30")
                .loginAs(Web.manager());

        web.run(new StatsController(statsService));

        ArgumentCaptor<LocalDate> fromCaptor = ArgumentCaptor.forClass(LocalDate.class);
        ArgumentCaptor<LocalDate> toCaptor = ArgumentCaptor.forClass(LocalDate.class);
        verify(statsService).topDrinks(fromCaptor.capture(), toCaptor.capture());
        assertEquals(LocalDate.of(2026, 11, 1), fromCaptor.getValue());
        assertEquals(LocalDate.of(2026, 11, 30), toCaptor.getValue());
        assertEquals(LocalDate.of(2026, 11, 1), web.attr("from"));
        assertEquals(LocalDate.of(2026, 11, 30), web.attr("to"));
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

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
import com.polycoffee.dto.TopDrink;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_01: xem top 5 đồ uống bán chạy khi không chọn ngày -> mặc định 30 ngày gần nhất. */
class TC_STATS_01_TopDrinksDefaultRangeControllerTest {

    @Test
    @DisplayName("TC_STATS_01: không có from/to -> topDrinks(hôm nay - 29 ngày, hôm nay), forward top-drinks.jsp")
    void defaultRangeIsLast30Days() throws Exception {
        // Chuẩn bị
        StatsService statsService = mock(StatsService.class);
        LocalDate today = LocalDate.now();
        List<TopDrink> top = List.of(new TopDrink(1, "Cà phê đen", 30, 600000));
        when(statsService.topDrinks(today.minusDays(29), today)).thenReturn(top);
        Web web = Web.get("/manager/stats/top-drinks").loginAs(Web.manager());

        // Thực hiện
        web.run(new StatsController(statsService));

        // Kiểm tra
        verify(statsService).topDrinks(today.minusDays(29), today);
        assertEquals(top, web.attr("topDrinks"));
        assertEquals(today, web.attr("to"));
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

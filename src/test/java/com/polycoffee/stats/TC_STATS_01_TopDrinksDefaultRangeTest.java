package com.polycoffee.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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

/** TC_STATS_01: top 5 đồ uống khi không có from/to, mặc định 30 ngày gần nhất. */
class TC_STATS_01_TopDrinksDefaultRangeTest {

    @Test
    @DisplayName("TC_STATS_01: không có from/to -> gọi topDrinks(hôm nay - 29 ngày, hôm nay), đặt attribute, forward view")
    void defaultRangeIsLast30Days() throws Exception {
        StatsService statsService = mock(StatsService.class);
        List<TopDrink> top = List.of(
                new TopDrink(1, "Cà phê sữa", 50, 1_250_000),
                new TopDrink(2, "Trà đào", 40, 1_000_000),
                new TopDrink(3, "Bạc xỉu", 30, 750_000),
                new TopDrink(4, "Cà phê đen", 20, 400_000),
                new TopDrink(5, "Trà sữa", 10, 300_000));
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(29);
        when(statsService.topDrinks(from, to)).thenReturn(top);
        Web web = Web.get("/manager/stats/top-drinks").loginAs(Web.manager());

        web.run(new StatsController(statsService));

        verify(statsService).topDrinks(from, to);
        assertEquals(top, web.attr("topDrinks"));
        assertEquals(5, web.<List<TopDrink>>attr("topDrinks").size());
        assertEquals(from, web.attr("from"));
        assertEquals(to, web.attr("to"));
        assertNull(web.attr("error"));
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

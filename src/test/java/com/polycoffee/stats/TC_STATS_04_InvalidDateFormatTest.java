package com.polycoffee.stats;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_04: tham số from sai định dạng ngày -> báo lỗi "Ngày không hợp lệ", không gọi service, vẫn forward view. */
class TC_STATS_04_InvalidDateFormatTest {

    @ParameterizedTest(name = "[{index}] from=\"{0}\"")
    @CsvSource({"abc", "2026-13-01", "31/12/2026", "2026-02-30"})
    @DisplayName("TC_STATS_04: from sai định dạng -> attribute error, service không được gọi, forward view")
    void invalidFromShowsError(String badFrom) {
        StatsService statsService = mock(StatsService.class);
        Web web = Web.get("/manager/stats/top-drinks", "from", badFrom, "to", "2026-11-30")
                .loginAs(Web.manager());

        assertDoesNotThrow(() -> web.run(new StatsController(statsService)));

        String error = web.attr("error");
        assertNotNull(error);
        assertTrue(error.contains("Ngày không hợp lệ"), error);
        assertTrue(error.contains(badFrom), error);
        assertEquals(badFrom, web.attr("from"));
        assertEquals("2026-11-30", web.attr("to"));
        assertNull(web.attr("topDrinks"));
        verify(statsService, never()).topDrinks(any(), any());
        verify(statsService, never()).revenue(any(), any());
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

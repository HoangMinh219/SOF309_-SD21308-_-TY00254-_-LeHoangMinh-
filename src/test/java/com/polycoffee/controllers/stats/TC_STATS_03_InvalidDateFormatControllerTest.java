package com.polycoffee.controllers.stats;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.controller.stats.StatsController;
import com.polycoffee.service.StatsService;
import com.polycoffee.support.Web;

/** TC_STATS_03: ngày sai định dạng không gây lỗi 500, trang hiện thông báo lỗi. */
class TC_STATS_03_InvalidDateFormatControllerTest {

    @ParameterizedTest(name = "from = \"{0}\"")
    @CsvSource({ "abc", "2026-13-01", "31/12/2026", "2026-02-30" })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("TC_STATS_03: from sai định dạng -> có lỗi 'Ngày không hợp lệ', không gọi service, vẫn forward view")
    void invalidDateShowsError(String from) throws Exception {
        // Chuẩn bị
        StatsService statsService = mock(StatsService.class);
        Web web = Web.get("/manager/stats/top-drinks", "from", from).loginAs(Web.manager());

        // Thực hiện
        assertDoesNotThrow(() -> web.run(new StatsController(statsService)));

        // Kiểm tra
        assertTrue(web.<String>attr("error").contains("Ngày không hợp lệ"));
        verify(statsService, never()).topDrinks(any(), any());
        assertEquals("/WEB-INF/views/manager/stats/top-drinks.jsp", web.forwardedTo());
    }
}

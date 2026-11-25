package com.polycoffee.stats;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.StatsDAO;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.StatsService;

/** TC_STATS_03: khoảng thời gian sai (from sau to, hoặc thiếu from/to) bị từ chối, DAO không được gọi. */
class TC_STATS_03_FromAfterToTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);

    @ParameterizedTest(name = "[{index}] from={0}, to={1}")
    @CsvSource({
            "2026-12-01, 2026-11-01, Ngày bắt đầu phải trước hoặc bằng ngày kết thúc",
            "'', 2026-11-01, Vui lòng chọn khoảng thời gian",
            "2026-11-01, '', Vui lòng chọn khoảng thời gian",
            "'', '', Vui lòng chọn khoảng thời gian"
    })
    @DisplayName("TC_STATS_03: topDrinks và revenue ném ValidationException, StatsDAO không được gọi")
    void invalidRangeRejected(String fromText, String toText, String message) {
        LocalDate from = fromText == null || fromText.isEmpty() ? null : LocalDate.parse(fromText);
        LocalDate to = toText == null || toText.isEmpty() ? null : LocalDate.parse(toText);
        StatsDAO statsDAO = mock(StatsDAO.class);
        StatsService service = new StatsService(statsDAO);

        ValidationException top = assertThrows(ValidationException.class, () -> service.topDrinks(from, to));
        ValidationException revenue = assertThrows(ValidationException.class, () -> service.revenue(from, to));

        assertEquals(message, top.getMessage());
        assertEquals(message, revenue.getMessage());
        verify(statsDAO, never()).topDrinks(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.anyInt());
        verify(statsDAO, never()).revenueByDay(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    @DisplayName("TC_STATS_03: from=2026-12-01 sau to=2026-11-01 -> thông báo chứa 'Ngày bắt đầu phải trước hoặc bằng'")
    void fromAfterToMessage() {
        StatsDAO statsDAO = mock(StatsDAO.class);
        StatsService service = new StatsService(statsDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.topDrinks(DEC_1, NOV_1));

        assertEquals("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc", ex.getMessage());
    }
}

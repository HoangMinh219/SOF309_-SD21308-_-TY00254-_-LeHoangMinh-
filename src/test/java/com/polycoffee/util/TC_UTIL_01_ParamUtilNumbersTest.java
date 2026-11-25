package com.polycoffee.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.Util.ParamUtil;

import jakarta.servlet.http.HttpServletRequest;

/** TC_UTIL_01: ParamUtil.getInt / getLong đọc số an toàn, sai hoặc thiếu thì trả về giá trị mặc định. */
class TC_UTIL_01_ParamUtilNumbersTest {

    private static HttpServletRequest requestWith(String value) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getParameter("n")).thenReturn(value);
        return req;
    }

    @ParameterizedTest(name = "getInt(\"{0}\") = {1}")
    @DisplayName("TC_UTIL_01: getInt trả giá trị hợp lệ, giá trị sai/thiếu trả về mặc định -1")
    @CsvSource(value = {
            "'12',   12",
            "' 7 ',  7",
            "'1,000', 1000",
            "'abc',  -1",
            "'',     -1",
            "NULL,   -1",
            "'3.5',  -1",
            "'0',    0",
            "'-5',   -5",
            "'2147483647', 2147483647",
            "'2147483648', -1"
    }, nullValues = "NULL")
    void getIntReturnsValueOrDefault(String raw, int expected) {
        HttpServletRequest req = requestWith(raw);

        int actual = assertDoesNotThrow(() -> ParamUtil.getInt(req, "n", -1));

        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "getLong(\"{0}\") = {1}")
    @DisplayName("TC_UTIL_01: getLong trả giá trị hợp lệ, giá trị sai/thiếu trả về mặc định -1")
    @CsvSource(value = {
            "'12',   12",
            "' 7 ',  7",
            "'1,000', 1000",
            "'abc',  -1",
            "'',     -1",
            "NULL,   -1",
            "'3.5',  -1",
            "'9999999999', 9999999999"
    }, nullValues = "NULL")
    void getLongReturnsValueOrDefault(String raw, long expected) {
        HttpServletRequest req = requestWith(raw);

        long actual = assertDoesNotThrow(() -> ParamUtil.getLong(req, "n", -1L));

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("TC_UTIL_01: tham số không tồn tại -> trả về giá trị mặc định được truyền vào")
    void missingParameterReturnsGivenDefault() {
        HttpServletRequest req = mock(HttpServletRequest.class);

        assertEquals(99, ParamUtil.getInt(req, "absent", 99));
        assertEquals(99L, ParamUtil.getLong(req, "absent", 99L));
    }
}

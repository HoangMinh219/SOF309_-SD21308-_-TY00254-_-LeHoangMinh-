package com.polycoffee.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.Util.ParamUtil;
import com.polycoffee.exception.ValidationException;

import jakarta.servlet.http.HttpServletRequest;

/** TC_UTIL_02: ParamUtil.getBoolean / getDate / buildQuery. */
class TC_UTIL_02_ParamUtilBooleanAndDateTest {

    private static HttpServletRequest requestWith(String value) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getParameter("p")).thenReturn(value);
        return req;
    }

    @ParameterizedTest(name = "getBoolean(\"{0}\") = {1}")
    @DisplayName("TC_UTIL_02: getBoolean nhận true/on/1 (không phân biệt hoa thường) là true, giá trị khác là false")
    @CsvSource(value = {
            "'true',  true",
            "'TRUE',  true",
            "'on',    true",
            "'ON',    true",
            "'1',     true",
            "' true ', true",
            "'false', false",
            "'off',   false",
            "'0',     false",
            "'abc',   false"
    }, nullValues = "NULL")
    void getBooleanParsesTruthyValues(String raw, boolean expected) {
        assertEquals(expected, ParamUtil.getBoolean(requestWith(raw), "p", false));
    }

    @ParameterizedTest(name = "getBoolean(\"{0}\", default={1}) = {1}")
    @DisplayName("TC_UTIL_02: getBoolean với chuỗi rỗng hoặc thiếu tham số trả về giá trị mặc định")
    @CsvSource(value = {
            "'',  false",
            "'',  true",
            "'  ', true",
            "NULL, false",
            "NULL, true"
    }, nullValues = "NULL")
    void getBooleanEmptyOrMissingReturnsDefault(String raw, boolean defaultValue) {
        assertEquals(defaultValue, ParamUtil.getBoolean(requestWith(raw), "p", defaultValue));
    }

    @Test
    @DisplayName("TC_UTIL_02: getDate hợp lệ 2026-11-25 -> LocalDate tương ứng")
    void getDateParsesIsoDate() {
        assertEquals(LocalDate.of(2026, 11, 25),
                ParamUtil.getDate(requestWith("2026-11-25"), "p", null));
    }

    @ParameterizedTest(name = "getDate(\"{0}\") trả về mặc định")
    @DisplayName("TC_UTIL_02: getDate rỗng hoặc thiếu -> trả về giá trị mặc định")
    @CsvSource(value = { "'  '", "''", "NULL" }, nullValues = "NULL")
    void getDateEmptyReturnsDefault(String raw) {
        LocalDate fallback = LocalDate.of(2020, 1, 1);

        assertEquals(fallback, ParamUtil.getDate(requestWith(raw), "p", fallback));
    }

    @ParameterizedTest(name = "getDate(\"{0}\") ném ValidationException")
    @DisplayName("TC_UTIL_02: getDate sai định dạng -> ném ValidationException có kèm giá trị lỗi")
    @CsvSource({ "'25/11/2026'", "'abc'", "'2026-13-01'", "'2026-02-30'" })
    void getDateInvalidFormatThrows(String raw) {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> ParamUtil.getDate(requestWith(raw), "p", null));

        assertTrue(ex.getMessage().contains("Ngày không hợp lệ"), ex.getMessage());
        assertTrue(ex.getMessage().contains(raw), ex.getMessage());
    }

    @Test
    @DisplayName("TC_UTIL_02: buildQuery(\"a\",\"x y\",\"b\",\"\") -> \"a=x+y&\" (bỏ giá trị rỗng, URL-encode)")
    void buildQuerySkipsEmptyAndEncodes() {
        assertEquals("a=x+y&", ParamUtil.buildQuery("a", "x y", "b", ""));
    }

    @Test
    @DisplayName("TC_UTIL_02: buildQuery bỏ giá trị null, mã hóa tiếng Việt và ký tự đặc biệt, giữ thứ tự")
    void buildQueryHandlesNullAndSpecialCharacters() {
        assertEquals("keyword=c%C3%A0+ph%C3%AA&q=a%26b%3Dc&", ParamUtil.buildQuery(
                "keyword", "cà phê", "skip", null, "q", "a&b=c", "empty", ""));
    }

    @Test
    @DisplayName("TC_UTIL_02: buildQuery không có tham số hoặc toàn giá trị rỗng -> chuỗi rỗng")
    void buildQueryEmptyReturnsEmptyString() {
        assertEquals("", ParamUtil.buildQuery());
        assertEquals("", ParamUtil.buildQuery("a", "", "b", null));
    }
}

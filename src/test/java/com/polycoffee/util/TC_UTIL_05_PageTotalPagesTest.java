package com.polycoffee.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.dto.Page;

/** TC_UTIL_05: Page.getTotalPages tính đúng số trang theo tổng số bản ghi, tổng 0 vẫn có 1 trang. */
class TC_UTIL_05_PageTotalPagesTest {

    @ParameterizedTest(name = "totalItems={0}, pageSize=10 -> {1} trang")
    @DisplayName("TC_UTIL_05: getTotalPages với pageSize = 10 theo bảng giá trị biên")
    @CsvSource({
            "0,  1",
            "1,  1",
            "9,  1",
            "10, 1",
            "11, 2",
            "20, 2",
            "21, 3",
            "100, 10",
            "101, 11"
    })
    void totalPagesWithPageSizeTen(long totalItems, int expectedPages) {
        Page<String> page = new Page<>(List.of(), 1, 10, totalItems);

        assertEquals(expectedPages, page.getTotalPages());
    }

    @ParameterizedTest(name = "totalItems={0}, pageSize={1} -> {2} trang")
    @DisplayName("TC_UTIL_05: getTotalPages với kích thước trang khác")
    @CsvSource({
            "0, 5, 1",
            "5, 5, 1",
            "6, 5, 2",
            "7, 1, 7",
            "3, 100, 1"
    })
    void totalPagesWithOtherPageSizes(long totalItems, int pageSize, int expectedPages) {
        Page<String> page = new Page<>(List.of(), 1, pageSize, totalItems);

        assertEquals(expectedPages, page.getTotalPages());
    }

    @Test
    @DisplayName("TC_UTIL_05: Page giữ nguyên items, page, pageSize, totalItems; DEFAULT_SIZE = 10")
    void gettersReturnConstructorValues() {
        List<String> items = List.of("a", "b");

        Page<String> page = new Page<>(items, 2, 10, 12);

        assertEquals(items, page.getItems());
        assertEquals(2, page.getPage());
        assertEquals(10, page.getPageSize());
        assertEquals(12L, page.getTotalItems());
        assertEquals(10, Page.DEFAULT_SIZE);
    }
}

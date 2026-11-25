package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.dto.Page;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_02: tìm theo tên + loại + trạng thái + trang; query giữ lại bộ lọc khi chuyển trang. */
class TC_DRINK_02_SearchByNameCategoryStatusTest {

    @Test
    @DisplayName("TC_DRINK_02: keyword=cà phê, categoryId=1, available=false, page=2 -> truyền đúng tham số và giữ query")
    void searchPassesAllFiltersAndBuildsQuery() throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Page<Drink> page = new Page<>(List.of(), 2, 10, 15);
        when(drinkService.search("cà phê", 1, false, 2)).thenReturn(page);
        Web web = Web.get("/manager/drinks", "keyword", "cà phê", "categoryId", "1",
                "available", "false", "page", "2").loginAs(Web.manager());

        web.run(new DrinkController(drinkService, categoryService));

        verify(drinkService).search("cà phê", 1, false, 2);
        assertSame(page, web.attr("page"));
        assertEquals("cà phê", web.attr("keyword"));
        assertEquals(Integer.valueOf(1), web.attr("categoryId"));
        assertEquals(Boolean.FALSE, web.attr("available"));
        String query = web.attr("query");
        assertTrue(query.contains("keyword=" + URLEncoder.encode("cà phê", StandardCharsets.UTF_8)), query);
        assertTrue(query.contains("categoryId=1"), query);
        assertTrue(query.contains("available=false"), query);
        assertFalse(query.contains("cà phê"), "keyword phải được URL-encode: " + query);
        assertEquals("/WEB-INF/views/manager/drink/list.jsp", web.forwardedTo());
    }
}

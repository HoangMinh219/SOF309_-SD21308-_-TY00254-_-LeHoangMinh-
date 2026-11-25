package com.polycoffee.controllers.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_02: tìm theo tên + loại + trạng thái + trang; query giữ lại bộ lọc khi chuyển trang. */
class TC_DRINK_02_SearchByNameCategoryStatusControllerTest {

    @Test
    @DisplayName("TC_DRINK_02: keyword=cà phê, categoryId=1, available=false, page=2 -> truyền đúng tham số và giữ query")
    void searchWithAllFilters() throws Exception {
        // Chuẩn bị
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Web web = Web.get("/manager/drinks", "keyword", "cà phê", "categoryId", "1",
                "available", "false", "page", "2").loginAs(Web.manager());

        // Thực hiện
        web.run(new DrinkController(drinkService, categoryService));

        // Kiểm tra
        verify(drinkService).search("cà phê", 1, false, 2);
        String query = web.attr("query");
        assertTrue(query.contains("keyword=c%C3%A0+ph%C3%AA"));
        assertTrue(query.contains("categoryId=1"));
        assertTrue(query.contains("available=false"));
        assertEquals("/WEB-INF/views/manager/drink/list.jsp", web.forwardedTo());
    }
}

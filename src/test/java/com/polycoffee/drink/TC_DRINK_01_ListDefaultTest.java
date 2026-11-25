package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Category;
import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.dto.Page;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_01: xem danh sách đồ uống mặc định (không tham số) -> search("", null, null, 1) và forward list.jsp. */
class TC_DRINK_01_ListDefaultTest {

    @Test
    @DisplayName("TC_DRINK_01: GET /manager/drinks không tham số -> gọi search mặc định, đặt attribute, forward list.jsp")
    void listWithoutParamsUsesDefaults() throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Page<Drink> page = new Page<>(List.of(new Drink(1, "Cà phê đen", null, 20000, 0, true, 1)), 1, 10, 1);
        List<Category> categories = List.of(new Category(1, "Cà phê"), new Category(2, "Trà"),
                new Category(3, "Sinh tố"), new Category(4, "Bánh"));
        when(drinkService.search("", null, null, 1)).thenReturn(page);
        when(categoryService.findAll()).thenReturn(categories);
        Web web = Web.get("/manager/drinks").loginAs(Web.manager());

        web.run(new DrinkController(drinkService, categoryService));

        verify(drinkService).search("", null, null, 1);
        assertSame(page, web.attr("page"));
        assertSame(categories, web.attr("categories"));
        assertEquals(4, web.<List<Category>>attr("categories").size());
        assertEquals("", web.attr("keyword"));
        assertEquals("", web.attr("query"));
        assertNull(web.attr("categoryId"));
        assertNull(web.attr("available"));
        assertEquals("/WEB-INF/views/manager/drink/list.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
    }
}

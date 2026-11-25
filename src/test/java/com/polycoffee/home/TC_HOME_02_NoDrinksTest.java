package com.polycoffee.home;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Category;
import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.home.HomeController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_HOME_02: không có đồ uống/loại nào (danh sách rỗng) vẫn forward tới home.jsp, không ném lỗi. */
class TC_HOME_02_NoDrinksTest {

    @Test
    @DisplayName("TC_HOME_02: danh sách rỗng -> vẫn forward home.jsp, drinks rỗng (không null), không ném lỗi")
    void emptyListsStillRenderHomePage() throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        List<Drink> noDrinks = new ArrayList<>();
        List<Category> noCategories = new ArrayList<>();
        when(drinkService.findAvailable()).thenReturn(noDrinks);
        when(categoryService.findAll()).thenReturn(noCategories);
        Web web = Web.get("/home");
        HomeController controller = new HomeController(drinkService, categoryService);

        assertDoesNotThrow(() -> web.run(controller));

        List<Drink> drinks = web.attr("drinks");
        List<Category> categories = web.attr("categories");
        assertSame(noDrinks, drinks);
        assertSame(noCategories, categories);
        verify(drinkService).findAvailable();
        verify(categoryService).findAll();
        assertNotNull(drinks);
        assertTrue(drinks.isEmpty());
        assertNotNull(categories);
        assertTrue(categories.isEmpty());
        assertEquals("/WEB-INF/views/home.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }
}

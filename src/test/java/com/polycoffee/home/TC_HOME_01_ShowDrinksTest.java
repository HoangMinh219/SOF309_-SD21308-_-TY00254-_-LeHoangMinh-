package com.polycoffee.home;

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
import com.polycoffee.controller.home.HomeController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_HOME_01: khách xem trang chủ, nhận 3 đồ uống đang bán và 2 loại, forward tới home.jsp. */
class TC_HOME_01_ShowDrinksTest {

    @Test
    @DisplayName("TC_HOME_01: GET /home -> attribute drinks (3) và categories (2), forward /WEB-INF/views/home.jsp")
    void showsAvailableDrinksAndCategories() throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        List<Drink> drinks = List.of(
                new Drink(1, "Cà phê sữa", "ca-phe-sua.jpg", 25000, 0.0, true, 1),
                new Drink(2, "Bạc xỉu", "bac-xiu.jpg", 30000, 0.1, true, 1),
                new Drink(3, "Trà đào", "tra-dao.jpg", 35000, 0.0, true, 2));
        List<Category> categories = List.of(new Category(1, "Cà phê"), new Category(2, "Trà"));
        when(drinkService.findAvailable()).thenReturn(drinks);
        when(categoryService.findAll()).thenReturn(categories);
        Web web = Web.get("/home");

        web.run(new HomeController(drinkService, categoryService));

        List<Drink> shownDrinks = web.attr("drinks");
        List<Category> shownCategories = web.attr("categories");
        assertEquals(3, shownDrinks.size());
        assertEquals(2, shownCategories.size());
        assertSame(drinks, shownDrinks);
        assertSame(categories, shownCategories);
        verify(drinkService).findAvailable();
        verify(categoryService).findAll();
        assertEquals("/WEB-INF/views/home.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }
}

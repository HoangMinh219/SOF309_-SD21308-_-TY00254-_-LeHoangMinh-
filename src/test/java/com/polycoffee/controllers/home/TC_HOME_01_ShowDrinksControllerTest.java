package com.polycoffee.controllers.home;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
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
class TC_HOME_01_ShowDrinksControllerTest {

    @Test
    @DisplayName("TC_HOME_01: GET /home -> drinks (3), categories (2), forward home.jsp")
    void showsDrinksAndCategories() throws Exception {
        // Chuẩn bị: service giả trả 3 đồ uống và 2 loại
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        when(drinkService.findAvailable()).thenReturn(List.of(
                new Drink(1, "Cà phê đen", "a.jpg", 20000, 0.0, true, 1),
                new Drink(2, "Cà phê sữa", "b.jpg", 25000, 0.0, true, 1),
                new Drink(3, "Trà đào", "c.jpg", 30000, 0.0, true, 2)));
        when(categoryService.findAll()).thenReturn(List.of(new Category(1, "Cà phê"), new Category(2, "Trà")));
        Web web = Web.get("/home");

        // Thực hiện
        web.run(new HomeController(drinkService, categoryService));

        // Kiểm tra
        List<Drink> drinks = web.attr("drinks");
        List<Category> categories = web.attr("categories");
        assertEquals(3, drinks.size());
        assertEquals(2, categories.size());
        assertEquals("/WEB-INF/views/home.jsp", web.forwardedTo());
    }
}

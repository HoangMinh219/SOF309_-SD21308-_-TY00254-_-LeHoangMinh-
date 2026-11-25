package com.polycoffee.controllers.home;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.home.HomeController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_HOME_02: không có đồ uống/loại nào (danh sách rỗng) vẫn forward tới home.jsp, không ném lỗi. */
class TC_HOME_02_NoDrinksControllerTest {

    @Test
    @DisplayName("TC_HOME_02: danh sách rỗng -> vẫn forward home.jsp, drinks rỗng (không null)")
    void emptyListsStillShowHomePage() throws Exception {
        // Chuẩn bị: service giả trả danh sách rỗng
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        when(drinkService.findAvailable()).thenReturn(new ArrayList<>());
        when(categoryService.findAll()).thenReturn(new ArrayList<>());
        Web web = Web.get("/home");
        HomeController controller = new HomeController(drinkService, categoryService);

        // Thực hiện
        assertDoesNotThrow(() -> web.run(controller));

        // Kiểm tra
        List<Drink> drinks = web.attr("drinks");
        assertNotNull(drinks);
        assertTrue(drinks.isEmpty());
        assertEquals("/WEB-INF/views/home.jsp", web.forwardedTo());
    }
}

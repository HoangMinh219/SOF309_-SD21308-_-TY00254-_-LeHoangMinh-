package com.polycoffee.controllers.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_04: thêm đồ uống từ form (không có ảnh); giảm giá 10% đổi thành 0.1; redirect về danh sách. */
class TC_DRINK_04_CreateDrinkFromFormControllerTest {

    @Test
    @DisplayName("TC_DRINK_04: POST save (id rỗng) -> create(Drink đúng dữ liệu), redirect /polycoffee/manager/drinks")
    void saveCreatesDrink() throws Exception {
        // Chuẩn bị
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Web web = Web.post("/manager/drinks", "action", "save", "id", "", "name", "Trà sữa",
                "unitPrice", "25000", "discount", "10", "categoryId", "2", "available", "true")
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new DrinkController(drinkService, categoryService));

        // Kiểm tra
        ArgumentCaptor<Drink> captor = ArgumentCaptor.forClass(Drink.class);
        verify(drinkService).create(captor.capture());
        Drink drink = captor.getValue();
        assertEquals("Trà sữa", drink.getName());
        assertEquals(25000, drink.getUnitPrice());
        assertEquals(0.1, drink.getDiscount(), 0.0001);
        assertEquals(2, drink.getCategoryId());
        assertTrue(drink.isAvailable());
        assertEquals("/polycoffee/manager/drinks", web.redirectedTo());
    }
}

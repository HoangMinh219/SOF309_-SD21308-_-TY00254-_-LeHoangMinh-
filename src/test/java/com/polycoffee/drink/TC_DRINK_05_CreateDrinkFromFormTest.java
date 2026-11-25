package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_05: thêm đồ uống từ form (không có ảnh); giảm giá 10% đổi thành 0.1; redirect về danh sách. */
class TC_DRINK_05_CreateDrinkFromFormTest {

    @Test
    @DisplayName("TC_DRINK_05: POST save (id rỗng) -> create(Drink đúng dữ liệu), redirect /polycoffee/manager/drinks")
    void saveWithoutIdCreatesDrink() throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Web web = Web.post("/manager/drinks", "action", "save", "id", "", "name", "Trà sữa",
                "unitPrice", "25000", "discount", "10", "categoryId", "2", "available", "true")
                .loginAs(Web.manager());

        web.run(new DrinkController(drinkService, categoryService));

        ArgumentCaptor<Drink> captor = ArgumentCaptor.forClass(Drink.class);
        verify(drinkService).create(captor.capture());
        verify(drinkService, never()).update(org.mockito.ArgumentMatchers.any());
        Drink d = captor.getValue();
        assertNull(d.getId());
        assertEquals("Trà sữa", d.getName());
        assertEquals(25000L, d.getUnitPrice());
        assertEquals(0.1, d.getDiscount(), 1e-9);
        assertEquals(Integer.valueOf(2), d.getCategoryId());
        assertTrue(d.isAvailable());
        assertNull(d.getImage());
        assertEquals("/polycoffee/manager/drinks", web.redirectedTo());
        assertEquals("Đã thêm đồ uống", web.sessionAttr("flash"));
    }
}

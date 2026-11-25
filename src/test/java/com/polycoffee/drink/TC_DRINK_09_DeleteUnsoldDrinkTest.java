package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Drink;
import com.polycoffee.service.DrinkService;

/** TC_DRINK_09: xóa đồ uống chưa bán (countByDrink = 0) -> DrinkDAO.delete(10) đúng 1 lần. */
class TC_DRINK_09_DeleteUnsoldDrinkTest {

    @Test
    @DisplayName("TC_DRINK_09: xóa đồ uống chưa bán -> không lỗi, DrinkDAO.delete(10) gọi đúng 1 lần")
    void unsoldDrinkIsDeleted() {
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        BillDetailDAO billDetailDAO = mock(BillDetailDAO.class);
        when(drinkDAO.findById(10)).thenReturn(new Drink(10, "Trà chanh", null, 15000, 0, true, 2));
        when(billDetailDAO.countByDrink(10)).thenReturn(0L);
        DrinkService service = new DrinkService(drinkDAO, mock(CategoryDAO.class), billDetailDAO);

        assertDoesNotThrow(() -> service.delete(10));

        verify(billDetailDAO).countByDrink(10);
        verify(drinkDAO, times(1)).delete(10);
        verify(drinkDAO, times(1)).delete(anyInt());
    }
}

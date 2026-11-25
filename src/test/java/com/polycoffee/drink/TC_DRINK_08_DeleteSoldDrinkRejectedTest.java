package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Drink;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.DrinkService;

/** TC_DRINK_08: không xóa được đồ uống đã được bán (countByDrink = 4). */
class TC_DRINK_08_DeleteSoldDrinkRejectedTest {

    @Test
    @DisplayName("TC_DRINK_08: xóa đồ uống đã bán 4 dòng hóa đơn -> ValidationException, không gọi DrinkDAO.delete")
    void soldDrinkCannotBeDeleted() {
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        BillDetailDAO billDetailDAO = mock(BillDetailDAO.class);
        when(drinkDAO.findById(1)).thenReturn(new Drink(1, "Cà phê đen", null, 20000, 0, true, 1));
        when(billDetailDAO.countByDrink(1)).thenReturn(4L);
        DrinkService service = new DrinkService(drinkDAO, mock(CategoryDAO.class), billDetailDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.delete(1));

        assertTrue(ex.getMessage().contains("Đồ uống đã được bán, không thể xóa"), ex.getMessage());
        verify(billDetailDAO).countByDrink(1);
        verify(drinkDAO, never()).delete(anyInt());
    }
}

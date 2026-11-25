package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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

/** TC_DRINK_07: tạo đồ uống với loại không tồn tại (hoặc null) -> ValidationException "Loại đồ uống không tồn tại". */
class TC_DRINK_07_CategoryNotExistTest {

    @Test
    @DisplayName("TC_DRINK_07: categoryId=999 không tồn tại -> ValidationException, không insert")
    void unknownCategoryRejected() {
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        when(categoryDAO.findById(999)).thenReturn(null);
        DrinkService service = new DrinkService(drinkDAO, categoryDAO, mock(BillDetailDAO.class));
        Drink d = new Drink(null, "Trà đào", null, 30000, 0, true, 999);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(d));

        assertTrue(ex.getMessage().contains("Loại đồ uống không tồn tại"), ex.getMessage());
        verify(categoryDAO).findById(999);
        verify(drinkDAO, never()).insert(any());
    }

    @Test
    @DisplayName("TC_DRINK_07: categoryId=null -> ValidationException, không insert")
    void nullCategoryRejected() {
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        DrinkService service = new DrinkService(drinkDAO, categoryDAO, mock(BillDetailDAO.class));
        Drink d = new Drink(null, "Trà đào", null, 30000, 0, true, null);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(d));

        assertTrue(ex.getMessage().contains("Loại đồ uống không tồn tại"), ex.getMessage());
        verify(drinkDAO, never()).insert(any());
    }
}

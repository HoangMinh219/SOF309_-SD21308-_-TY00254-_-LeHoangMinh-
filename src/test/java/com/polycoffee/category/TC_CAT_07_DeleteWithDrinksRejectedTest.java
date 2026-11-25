package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.CategoryService;

/** TC_CAT_07: delete(1) khi loại đã có 3 đồ uống -> ValidationException, CategoryDAO.delete không được gọi. */
class TC_CAT_07_DeleteWithDrinksRejectedTest {

    @Test
    @DisplayName("TC_CAT_07: xóa loại đã có 3 đồ uống -> ValidationException, delete không được gọi")
    void deleteCategoryWithDrinksRejected() {
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        when(categoryDAO.findById(1)).thenReturn(new Category(1, "Cà phê"));
        when(drinkDAO.countByCategory(1)).thenReturn(3L);
        CategoryService service = new CategoryService(categoryDAO, drinkDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.delete(1));

        assertEquals("Loại đồ uống đã có đồ uống, không thể xóa", ex.getMessage());
        verify(drinkDAO).countByCategory(1);
        verify(categoryDAO, never()).delete(anyInt());
    }
}

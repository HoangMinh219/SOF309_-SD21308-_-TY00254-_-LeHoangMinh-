package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.exception.DuplicateException;
import com.polycoffee.service.CategoryService;

/** TC_CAT_06: create("cà phê") khi findByName trả Category(1, "Cà phê") -> DuplicateException, không insert. */
class TC_CAT_06_DuplicateNameTest {

    @Test
    @DisplayName("TC_CAT_06: tên trùng (khác hoa thường) -> DuplicateException, insert không được gọi")
    void duplicateNameRejected() {
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        when(categoryDAO.findByName("cà phê")).thenReturn(new Category(1, "Cà phê"));
        CategoryService service = new CategoryService(categoryDAO, drinkDAO);

        DuplicateException ex = assertThrows(DuplicateException.class, () -> service.create("cà phê"));

        assertEquals("Tên loại đồ uống đã tồn tại", ex.getMessage());
        verify(categoryDAO).findByName("cà phê");
        verify(categoryDAO, never()).insert(any());
    }
}

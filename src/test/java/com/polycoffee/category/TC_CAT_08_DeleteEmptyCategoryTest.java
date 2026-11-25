package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.service.CategoryService;

/** TC_CAT_08: delete(5) khi loại chưa có đồ uống -> không ném lỗi, CategoryDAO.delete(5) được gọi đúng 1 lần. */
class TC_CAT_08_DeleteEmptyCategoryTest {

    @Test
    @DisplayName("TC_CAT_08: xóa loại chưa có đồ uống -> không lỗi, delete(5) gọi đúng 1 lần")
    void deleteEmptyCategorySucceeds() {
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        when(categoryDAO.findById(5)).thenReturn(new Category(5, "Mới tạo"));
        when(drinkDAO.countByCategory(5)).thenReturn(0L);
        CategoryService service = new CategoryService(categoryDAO, drinkDAO);

        assertDoesNotThrow(() -> service.delete(5));

        verify(drinkDAO).countByCategory(5);
        verify(categoryDAO, times(1)).delete(5);
        verify(categoryDAO, times(1)).delete(anyInt());
    }
}

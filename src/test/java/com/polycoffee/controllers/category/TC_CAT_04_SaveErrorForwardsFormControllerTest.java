package com.polycoffee.controllers.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_04: lưu loại đồ uống sai (Controller + CategoryService thật + DAO giả) -> forward form.jsp kèm lỗi. */
class TC_CAT_04_SaveErrorForwardsFormControllerTest {

    @ParameterizedTest(name = "tên = \"{0}\" x {1} lần -> {2}")
    @CsvSource({
            "' ', 1, không được để trống",
            "a, 101, tối đa 100 ký tự",
            "Cà phê, 1, đã tồn tại"
    })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("TC_CAT_04: tên rỗng / dài 101 ký tự / trùng -> forward form.jsp, có lỗi, không insert")
    void invalidNameForwardsForm(String name, int times, String expectedMessage) throws Exception {
        // Chuẩn bị: trong DB đã có loại "Cà phê"
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        when(categoryDAO.findByName("Cà phê")).thenReturn(new Category(1, "Cà phê"));
        Web web = Web.post("/manager/categories", "action", "save", "name", name.repeat(times))
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(new CategoryService(categoryDAO, mock(DrinkDAO.class))));

        // Kiểm tra
        assertEquals("/WEB-INF/views/manager/category/form.jsp", web.forwardedTo());
        assertTrue(web.<String>attr("error").contains(expectedMessage));
        assertNull(web.redirectedTo());
        verify(categoryDAO, never()).insert(any());
    }

    @Test
    @DisplayName("TC_CAT_04: tên đúng 100 ký tự (biên hợp lệ) -> insert và redirect danh sách")
    void nameWithMaxLengthIsAccepted() throws Exception {
        // Chuẩn bị
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        Web web = Web.post("/manager/categories", "action", "save", "name", "a".repeat(100))
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(new CategoryService(categoryDAO, mock(DrinkDAO.class))));

        // Kiểm tra
        verify(categoryDAO).insert(new Category(null, "a".repeat(100)));
        assertEquals("/polycoffee/manager/categories", web.redirectedTo());
    }
}

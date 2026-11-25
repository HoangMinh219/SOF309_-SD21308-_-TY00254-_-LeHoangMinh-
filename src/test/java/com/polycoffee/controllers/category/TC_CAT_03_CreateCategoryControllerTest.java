package com.polycoffee.controllers.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_03: POST action=save -> id rỗng gọi create(name), id=5 gọi update(5, name), rồi redirect về danh sách. */
class TC_CAT_03_CreateCategoryControllerTest {

    @Test
    @DisplayName("TC_CAT_03: lưu với id rỗng -> create(\"Sinh tố\") 1 lần, không update, redirect danh sách")
    void saveWithoutIdCreatesCategory() throws Exception {
        // Chuẩn bị
        CategoryService service = mock(CategoryService.class);
        Web web = Web.post("/manager/categories", "action", "save", "id", "", "name", "Sinh tố")
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(service));

        // Kiểm tra
        verify(service, times(1)).create("Sinh tố");
        verify(service, never()).update(anyInt(), anyString());
        assertNotNull(web.sessionAttr("flash"));
        assertEquals("/polycoffee/manager/categories", web.redirectedTo());
    }

    @Test
    @DisplayName("TC_CAT_03: lưu với id=5 -> update(5, name) thay vì create, redirect danh sách")
    void saveWithIdUpdatesCategory() throws Exception {
        // Chuẩn bị
        CategoryService service = mock(CategoryService.class);
        Web web = Web.post("/manager/categories", "action", "save", "id", "5", "name", "Sinh tố")
                .loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(service));

        // Kiểm tra
        verify(service).update(5, "Sinh tố");
        verify(service, never()).create(anyString());
        assertEquals("/polycoffee/manager/categories", web.redirectedTo());
    }
}

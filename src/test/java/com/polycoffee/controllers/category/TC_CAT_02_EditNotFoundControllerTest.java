package com.polycoffee.controllers.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_02: GET ?action=edit&id=9999 khi service ném NotFoundException -> sendError 404, không forward. */
class TC_CAT_02_EditNotFoundControllerTest {

    @Test
    @DisplayName("TC_CAT_02: sửa loại không tồn tại -> sendError 404 kèm thông báo, không forward")
    void editMissingCategorySendsNotFound() throws Exception {
        // Chuẩn bị
        CategoryService service = mock(CategoryService.class);
        String message = "Không tìm thấy loại đồ uống #9999";
        when(service.findById(9999)).thenThrow(new NotFoundException(message));
        Web web = Web.get("/manager/categories", "action", "edit", "id", "9999").loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(service));

        // Kiểm tra
        verify(web.resp).sendError(404, message);
        assertNull(web.forwardedTo());
    }
}

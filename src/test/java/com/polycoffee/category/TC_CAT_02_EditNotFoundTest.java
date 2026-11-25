package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_02: GET ?action=edit&id=9999 khi service ném NotFoundException -> sendError(404, thông báo), không forward. */
class TC_CAT_02_EditNotFoundTest {

    @Test
    @DisplayName("TC_CAT_02: sửa loại không tồn tại -> sendError 404 kèm thông báo, không forward")
    void editMissingCategorySendsNotFound() throws Exception {
        CategoryService service = mock(CategoryService.class);
        String message = "Không tìm thấy loại đồ uống #9999";
        when(service.findById(9999)).thenThrow(new NotFoundException(message));
        Web web = Web.get("/manager/categories", "action", "edit", "id", "9999").loginAs(Web.manager());

        web.run(new CategoryController(service));

        verify(service).findById(9999);
        verify(web.resp).sendError(404, message);
        assertEquals(404, web.errorStatus());
        assertNull(web.forwardedTo());
        assertNull(web.redirectedTo());
        verify(service, never()).update(anyInt(), anyString());
    }
}

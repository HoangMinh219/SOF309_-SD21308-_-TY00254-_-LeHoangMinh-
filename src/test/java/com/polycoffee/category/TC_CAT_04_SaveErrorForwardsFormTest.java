package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Category;
import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.exception.DuplicateException;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_04: POST save khi create ném DuplicateException -> forward lại form.jsp kèm error và category đã nhập. */
class TC_CAT_04_SaveErrorForwardsFormTest {

    @Test
    @DisplayName("TC_CAT_04: tên trùng -> forward form.jsp, có error, giữ tên đã nhập, không redirect")
    void duplicateNameForwardsBackToForm() throws Exception {
        CategoryService service = mock(CategoryService.class);
        when(service.create("Cà phê")).thenThrow(new DuplicateException("Tên loại đồ uống đã tồn tại"));
        Web web = Web.post("/manager/categories", "action", "save", "name", "Cà phê").loginAs(Web.manager());

        web.run(new CategoryController(service));

        verify(service).create("Cà phê");
        assertEquals("/WEB-INF/views/manager/category/form.jsp", web.forwardedTo());
        String error = web.attr("error");
        assertNotNull(error);
        assertEquals("Tên loại đồ uống đã tồn tại", error);
        Category kept = web.attr("category");
        assertNotNull(kept);
        assertEquals("Cà phê", kept.getName());
        assertNull(kept.getId());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }
}

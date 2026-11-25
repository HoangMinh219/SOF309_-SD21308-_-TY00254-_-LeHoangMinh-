package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Category;
import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_01: GET /manager/categories không có action -> attribute categories (4 phần tử), forward list.jsp. */
class TC_CAT_01_ListCategoriesTest {

    @Test
    @DisplayName("TC_CAT_01: liệt kê loại đồ uống -> categories có 4 phần tử, forward list.jsp")
    void listForwardsFourCategories() throws Exception {
        CategoryService service = mock(CategoryService.class);
        List<Category> categories = List.of(
                new Category(1, "Cà phê"), new Category(2, "Trà"),
                new Category(3, "Sinh tố"), new Category(4, "Nước ép"));
        when(service.findAll()).thenReturn(categories);
        Web web = Web.get("/manager/categories").loginAs(Web.manager());

        web.run(new CategoryController(service));

        verify(service).findAll();
        List<Category> actual = web.attr("categories");
        assertEquals(4, actual.size());
        assertEquals(categories, actual);
        assertEquals("/WEB-INF/views/manager/category/list.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }
}

package com.polycoffee.controllers.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Category;
import com.polycoffee.controller.category.CategoryController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.support.Web;

/** TC_CAT_01: GET /manager/categories không có action -> categories có 4 phần tử, forward list.jsp. */
class TC_CAT_01_ListCategoriesControllerTest {

    @Test
    @DisplayName("TC_CAT_01: liệt kê loại đồ uống -> categories có 4 phần tử, forward list.jsp")
    void listForwardsFourCategories() throws Exception {
        // Chuẩn bị
        CategoryService service = mock(CategoryService.class);
        when(service.findAll()).thenReturn(List.of(new Category(1, "Cà phê"), new Category(2, "Trà"),
                new Category(3, "Sinh tố"), new Category(4, "Nước ép")));
        Web web = Web.get("/manager/categories").loginAs(Web.manager());

        // Thực hiện
        web.run(new CategoryController(service));

        // Kiểm tra
        List<Category> categories = web.attr("categories");
        assertEquals(4, categories.size());
        assertEquals("/WEB-INF/views/manager/category/list.jsp", web.forwardedTo());
    }
}

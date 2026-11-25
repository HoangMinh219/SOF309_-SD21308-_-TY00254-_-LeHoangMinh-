package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.DisplayName;

import com.polycoffee.Entity.Drink;
import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.dto.Page;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/**
 * TC_DRINK_03: tham số page sai định dạng không gây NumberFormatException, được đưa về 1
 * (số hợp lệ được giữ nguyên, việc kẹp về trang hợp lệ do DrinkService đảm nhiệm).
 */
class TC_DRINK_03_InvalidPageParamTest {

    @ParameterizedTest(name = "page=\"{0}\" -> service nhận {1}")
    @CsvSource(value = {
            "abc,1",
            "'',1",
            "0,0",
            "-3,-3",
            "NIL,1",
            "2,2"
    }, nullValues = "NIL")
    @DisplayName("TC_DRINK_03: page không hợp lệ -> không ném lỗi, giá trị gửi cho service đúng, vẫn forward list.jsp")
    void invalidPageIsHandled(String pageParam, int expectedPageForService) throws Exception {
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        when(drinkService.search(any(), any(), any(), anyInt())).thenReturn(new Page<Drink>(List.of(), 1, 10, 0));
        Web web = Web.get("/manager/drinks", "page", pageParam).loginAs(Web.manager());

        assertDoesNotThrow(() -> web.run(new DrinkController(drinkService, categoryService)));

        verify(drinkService).search(eq(""), eq(null), eq(null), eq(expectedPageForService));
        assertEquals("/WEB-INF/views/manager/drink/list.jsp", web.forwardedTo());
    }
}

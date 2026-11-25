package com.polycoffee.controllers.drink;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.controller.drink.DrinkController;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_DRINK_03: tham số page sai định dạng không gây NumberFormatException, được đưa về 1. */
class TC_DRINK_03_InvalidPageParamControllerTest {

    @ParameterizedTest(name = "page=\"{0}\" -> service nhận {1}")
    @CsvSource(value = { "abc,1", "'',1", "0,0", "-3,-3", "NIL,1" }, nullValues = "NIL")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("TC_DRINK_03: page không hợp lệ -> không ném lỗi, vẫn forward list.jsp")
    void invalidPageParam(String pageParam, int expectedPage) throws Exception {
        // Chuẩn bị
        DrinkService drinkService = mock(DrinkService.class);
        CategoryService categoryService = mock(CategoryService.class);
        Web web = Web.get("/manager/drinks", "page", pageParam).loginAs(Web.manager());

        // Thực hiện
        assertDoesNotThrow(() -> web.run(new DrinkController(drinkService, categoryService)));

        // Kiểm tra
        verify(drinkService).search("", null, null, expectedPage);
        assertEquals("/WEB-INF/views/manager/drink/list.jsp", web.forwardedTo());
    }
}

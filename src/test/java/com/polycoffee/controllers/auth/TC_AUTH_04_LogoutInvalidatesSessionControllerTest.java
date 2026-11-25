package com.polycoffee.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.auth.AuthController;
import com.polycoffee.service.AuthService;
import com.polycoffee.support.Web;

/** TC_AUTH_04: đăng xuất hủy session đúng một lần và chuyển về /login. */
class TC_AUTH_04_LogoutInvalidatesSessionControllerTest {

    @Test
    @DisplayName("TC_AUTH_04: GET /logout khi đã đăng nhập -> session.invalidate() 1 lần, redirect /login")
    void logoutInvalidatesSessionAndRedirects() throws Exception {
        // Chuẩn bị
        AuthService authService = mock(AuthService.class);
        Web web = Web.get("/logout").loginAs(Web.manager());

        // Thực hiện
        web.run(new AuthController(authService));

        // Kiểm tra
        verify(web.session, times(1)).invalidate();
        assertEquals("/polycoffee/login", web.redirectedTo());
    }
}

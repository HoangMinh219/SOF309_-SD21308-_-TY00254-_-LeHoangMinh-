package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.auth.AuthController;
import com.polycoffee.service.AuthService;
import com.polycoffee.support.Web;

/** TC_AUTH_07: đăng xuất hủy session đúng một lần và chuyển về /login. */
class TC_AUTH_07_LogoutInvalidatesSessionTest {

    @Test
    @DisplayName("TC_AUTH_07: GET /logout khi đã đăng nhập -> session.invalidate() 1 lần, redirect /login")
    void logoutInvalidatesSessionAndRedirects() throws Exception {
        AuthService authService = mock(AuthService.class);
        Web web = Web.get("/logout").loginAs(Web.manager());

        web.run(new AuthController(authService));

        verify(web.session, times(1)).invalidate();
        assertEquals("/polycoffee/login", web.redirectedTo());
        assertNull(web.forwardedTo());
        verifyNoInteractions(authService);
    }
}

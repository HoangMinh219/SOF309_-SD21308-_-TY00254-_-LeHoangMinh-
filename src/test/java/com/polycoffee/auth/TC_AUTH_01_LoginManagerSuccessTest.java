package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.auth.AuthController;
import com.polycoffee.service.AuthService;
import com.polycoffee.support.Web;

/** TC_AUTH_01: quản lý đăng nhập đúng, lưu session và chuyển tới /manager/bills. */
class TC_AUTH_01_LoginManagerSuccessTest {

    @Test
    @DisplayName("TC_AUTH_01: đăng nhập quản lý thành công -> lưu session, redirect /manager/bills")
    void managerLoginRedirectsToManagerHome() throws Exception {
        AuthService authService = mock(AuthService.class);
        User manager = new User(1, "Nguyễn Quản Lý", "manager@polycoffee.com", "hash", true, true);
        when(authService.login("manager@polycoffee.com", "123456")).thenReturn(manager);
        Web web = Web.post("/login", "email", "manager@polycoffee.com", "password", "123456");

        web.run(new AuthController(authService));

        verify(authService).login("manager@polycoffee.com", "123456");
        assertEquals(manager, web.sessionAttr("user"));
        assertEquals("/polycoffee/manager/bills", web.redirectedTo());
        assertNull(web.forwardedTo());
    }
}

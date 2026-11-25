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

/** TC_AUTH_02: nhân viên đăng nhập đúng, lưu session và chuyển tới /staff/bills. */
class TC_AUTH_02_LoginStaffSuccessTest {

    @Test
    @DisplayName("TC_AUTH_02: đăng nhập nhân viên thành công -> lưu session, redirect /staff/bills")
    void staffLoginRedirectsToStaffHome() throws Exception {
        AuthService authService = mock(AuthService.class);
        User staff = new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", "hash", false, true);
        when(authService.login("staff1@polycoffee.com", "123456")).thenReturn(staff);
        Web web = Web.post("/login", "email", "staff1@polycoffee.com", "password", "123456");

        web.run(new AuthController(authService));

        verify(authService).login("staff1@polycoffee.com", "123456");
        assertEquals(staff, web.sessionAttr("user"));
        assertEquals("/polycoffee/staff/bills", web.redirectedTo());
        assertNull(web.forwardedTo());
    }
}

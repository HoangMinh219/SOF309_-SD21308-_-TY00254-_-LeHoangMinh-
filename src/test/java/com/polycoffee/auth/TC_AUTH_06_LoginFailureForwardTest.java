package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.controller.auth.AuthController;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;
import com.polycoffee.support.Web;

/** TC_AUTH_06: đăng nhập thất bại -> forward lại trang login kèm thông báo lỗi và email đã nhập. */
class TC_AUTH_06_LoginFailureForwardTest {

    @Test
    @DisplayName("TC_AUTH_06: service ném ValidationException -> forward login.jsp, có error + email, không có user, không redirect")
    void failedLoginForwardsBackToLoginPage() throws Exception {
        AuthService authService = mock(AuthService.class);
        when(authService.login("manager@polycoffee.com", "sai"))
                .thenThrow(new ValidationException("Sai email hoặc mật khẩu"));
        Web web = Web.post("/login", "email", "manager@polycoffee.com", "password", "sai");

        web.run(new AuthController(authService));

        verify(authService).login("manager@polycoffee.com", "sai");
        assertEquals("/WEB-INF/views/auth/login.jsp", web.forwardedTo());
        assertEquals("Sai email hoặc mật khẩu", web.<String>attr("error"));
        assertEquals("manager@polycoffee.com", web.<String>attr("email"));
        assertNull(web.sessionAttr("user"));
        assertNull(web.redirectedTo());
    }
}

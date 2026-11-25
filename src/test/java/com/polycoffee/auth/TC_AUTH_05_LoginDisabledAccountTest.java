package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;

/** TC_AUTH_05: tài khoản bị khóa không đăng nhập được dù đúng mật khẩu. */
class TC_AUTH_05_LoginDisabledAccountTest {
    // SHA-256("123456")
    private static final String HASH_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    @Test
    @DisplayName("TC_AUTH_05: tài khoản enabled=false, đúng mật khẩu -> 'Tài khoản đã bị khóa'")
    void disabledAccountIsRejected() {
        UserDAO userDAO = mock(UserDAO.class);
        User disabled = new User(4, "Nhân viên 3", "staff3@polycoffee.com", HASH_123456, false, false);
        when(userDAO.findByEmail("staff3@polycoffee.com")).thenReturn(disabled);
        AuthService service = new AuthService(userDAO);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.login("staff3@polycoffee.com", "123456"));

        assertTrue(ex.getMessage().contains("Tài khoản đã bị khóa"), ex.getMessage());
        // thông báo đầy đủ theo SPECIFICATIONS.md mục 7.1
        assertEquals("Tài khoản đã bị khóa, vui lòng liên hệ quản lý", ex.getMessage());
        verify(userDAO).findByEmail("staff3@polycoffee.com");
        verify(userDAO, never()).updatePassword(anyInt(), anyString());
    }
}

package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;

/** TC_AUTH_03: email không tồn tại hoặc sai mật khẩu đều báo cùng một thông báo, không lộ email có tồn tại. */
class TC_AUTH_03_LoginWrongCredentialsTest {
    // SHA-256("123456")
    private static final String HASH_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    @ParameterizedTest(name = "[{index}] {0} / {1}")
    @CsvSource({
        "nobody@polycoffee.com, 123456",
        "manager@polycoffee.com, sai-mat-khau"
    })
    @DisplayName("TC_AUTH_03: email lạ hoặc sai mật khẩu -> ValidationException 'Sai email hoặc mật khẩu'")
    void wrongCredentialsThrowSameMessage(String email, String password) {
        UserDAO userDAO = mock(UserDAO.class);
        User manager = new User(1, "Nguyễn Quản Lý", "manager@polycoffee.com", HASH_123456, true, true);
        when(userDAO.findByEmail("manager@polycoffee.com")).thenReturn(manager);
        when(userDAO.findByEmail("nobody@polycoffee.com")).thenReturn(null);
        AuthService service = new AuthService(userDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.login(email, password));

        assertEquals("Sai email hoặc mật khẩu", ex.getMessage());
        verify(userDAO).findByEmail(email);
    }
}

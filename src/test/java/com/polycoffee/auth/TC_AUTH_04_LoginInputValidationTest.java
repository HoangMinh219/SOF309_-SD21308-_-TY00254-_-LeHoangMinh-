package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;

/** TC_AUTH_04: dữ liệu đăng nhập sai định dạng bị chặn trước khi gọi UserDAO.findByEmail. */
class TC_AUTH_04_LoginInputValidationTest {

    @ParameterizedTest(name = "[{index}] email=''{0}'' password=''{1}''")
    @CsvSource(value = {
        "'', 123456, Email không được để trống",
        "abc, 123456, Email không đúng định dạng",
        "a@b, 123456, Email không đúng định dạng",
        "manager@polycoffee.com, '', Mật khẩu không được để trống",
        "manager@polycoffee.com, NULL, Mật khẩu không được để trống"
    }, nullValues = "NULL")
    @DisplayName("TC_AUTH_04: email/mật khẩu không hợp lệ -> ValidationException, không gọi findByEmail")
    void invalidInputIsRejectedBeforeDao(String email, String password, String expectedMessage) {
        UserDAO userDAO = mock(UserDAO.class);
        AuthService service = new AuthService(userDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.login(email, password));

        assertEquals(expectedMessage, ex.getMessage());
        verify(userDAO, never()).findByEmail(anyString());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("longEmails")
    @DisplayName("TC_AUTH_04: email dài 101 ký tự -> 'Email không đúng định dạng', không gọi findByEmail")
    void tooLongEmailIsRejectedBeforeDao(String description, String email) {
        UserDAO userDAO = mock(UserDAO.class);
        AuthService service = new AuthService(userDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.login(email, "123456"));

        assertEquals("Email không đúng định dạng", ex.getMessage());
        verify(userDAO, never()).findByEmail(anyString());
    }

    static Stream<Arguments> longEmails() {
        String email101 = "a".repeat(101 - "@polycoffee.com".length()) + "@polycoffee.com";
        return Stream.of(Arguments.of("email dài 101 ký tự", email101));
    }
}

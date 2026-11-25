package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;

/** TC_AUTH_09: đổi mật khẩu với dữ liệu không hợp lệ -> ValidationException đúng thông báo, không cập nhật DB. */
class TC_AUTH_09_ChangePasswordInvalidTest {
    // SHA-256("123456")
    private static final String HASH_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";

    private static UserDAO daoWithUser() {
        UserDAO userDAO = mock(UserDAO.class);
        when(userDAO.findById(2)).thenReturn(
                new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", HASH_123456, false, true));
        return userDAO;
    }

    @ParameterizedTest(name = "[{index}] old=''{0}'' new=''{1}'' confirm=''{2}''")
    @CsvSource({
        "'', 654321, 654321, Mật khẩu hiện tại không được để trống",
        "123456, 12345, 12345, Mật khẩu mới phải từ 6 đến 50 ký tự",
        "123456, 654321, 111111, Xác nhận mật khẩu không khớp",
        "123456, 123456, 123456, Mật khẩu mới phải khác mật khẩu hiện tại",
        "sai-cu, 654321, 654321, Mật khẩu hiện tại không đúng"
    })
    @DisplayName("TC_AUTH_09: dữ liệu đổi mật khẩu không hợp lệ -> ValidationException, không gọi updatePassword")
    void invalidChangePasswordIsRejected(String oldPassword, String newPassword, String confirm, String expectedMessage) {
        UserDAO userDAO = daoWithUser();
        AuthService service = new AuthService(userDAO);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.changePassword(2, oldPassword, newPassword, confirm));

        assertEquals(expectedMessage, ex.getMessage());
        verify(userDAO, never()).updatePassword(anyInt(), anyString());
    }

    @ParameterizedTest(name = "[{index}] mật khẩu mới {0} ký tự")
    @ValueSource(ints = {51})
    @DisplayName("TC_AUTH_09: mật khẩu mới 51 ký tự (vượt biên) -> 'phải từ 6 đến 50 ký tự', không gọi updatePassword")
    void tooLongNewPasswordIsRejected(int length) {
        UserDAO userDAO = daoWithUser();
        AuthService service = new AuthService(userDAO);
        String tooLong = "x".repeat(length);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.changePassword(2, "123456", tooLong, tooLong));

        assertEquals("Mật khẩu mới phải từ 6 đến 50 ký tự", ex.getMessage());
        verify(userDAO, never()).updatePassword(anyInt(), anyString());
    }
}

package com.polycoffee.auth;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.service.AuthService;

/** TC_AUTH_08: đổi mật khẩu hợp lệ, lưu mật khẩu mới đã băm SHA-256 (không lưu thô). */
class TC_AUTH_08_ChangePasswordSuccessTest {
    // SHA-256("123456") và SHA-256("654321")
    private static final String HASH_123456 = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";
    private static final String HASH_654321 = "481f6cc0511143ccdd7e2d1b1b94faf0a700a8b49cd13922a70b5ae28acaa8c5";

    @Test
    @DisplayName("TC_AUTH_08: đổi mật khẩu thành công -> updatePassword(2, SHA-256(\"654321\")) đúng 1 lần")
    void changePasswordStoresHashedPassword() {
        UserDAO userDAO = mock(UserDAO.class);
        User staff = new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", HASH_123456, false, true);
        when(userDAO.findById(2)).thenReturn(staff);
        AuthService service = new AuthService(userDAO);

        assertDoesNotThrow(() -> service.changePassword(2, "123456", "654321", "654321"));

        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(userDAO, times(1)).updatePassword(eq(2), hash.capture());
        verify(userDAO, times(1)).updatePassword(anyInt(), anyString());
        assertEquals(HASH_654321, hash.getValue());
        assertNotEquals("654321", hash.getValue());
    }
}

package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;

/** TC_STAFF_08: gửi mail lỗi thì không đổi mật khẩu trong CSDL. */
class TC_STAFF_08_ResetPasswordMailFailsTest {

    @Test
    @DisplayName("TC_STAFF_08: MailSender ném RuntimeException(\"SMTP lỗi\") -> ValidationException, updatePassword không được gọi")
    void mailFailureKeepsOldPassword() {
        UserDAO userDAO = mock(UserDAO.class);
        MailSender mailSender = mock(MailSender.class);
        when(userDAO.findById(2))
                .thenReturn(new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", "oldHash", false, true));
        doThrow(new RuntimeException("SMTP lỗi")).when(mailSender).send(anyString(), anyString(), anyString());
        UserService service = new UserService(userDAO, mock(BillDAO.class), mailSender);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.resetPassword(2));

        assertTrue(ex.getMessage().contains("mật khẩu chưa được đổi"), ex.getMessage());
        verify(mailSender).send(eq("staff1@polycoffee.com"), anyString(), anyString());
        verify(userDAO, never()).updatePassword(anyInt(), anyString());
    }
}

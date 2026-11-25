package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.PasswordUtil;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;

/** TC_STAFF_07: cấp lại mật khẩu thành công, mật khẩu lưu DB (SHA-256) khớp mật khẩu gửi trong email. */
class TC_STAFF_07_ResetPasswordSuccessTest {

    @Test
    @DisplayName("TC_STAFF_07: reset mật khẩu id=2 -> gửi mail tới staff1, DB lưu SHA-256 của mật khẩu 8 ký tự trong thư")
    void resetPasswordSendsMailAndStoresMatchingHash() {
        UserDAO userDAO = mock(UserDAO.class);
        MailSender mailSender = mock(MailSender.class);
        User staff = new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", "oldHash", false, true);
        when(userDAO.findById(2)).thenReturn(staff);
        UserService service = new UserService(userDAO, mock(BillDAO.class), mailSender);

        service.resetPassword(2);

        ArgumentCaptor<String> to = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> body = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> savedHash = ArgumentCaptor.forClass(String.class);
        InOrder order = inOrder(mailSender, userDAO);
        order.verify(mailSender).send(to.capture(), anyString(), body.capture());
        order.verify(userDAO).updatePassword(eq(2), savedHash.capture());

        assertEquals("staff1@polycoffee.com", to.getValue());
        Matcher m = Pattern.compile("Mật khẩu mới của bạn là: (\\S+)").matcher(body.getValue());
        assertTrue(m.find(), "Nội dung thư phải chứa mật khẩu mới: " + body.getValue());
        String newPassword = m.group(1);
        assertEquals(8, newPassword.length());
        assertTrue(newPassword.matches("[A-Za-z0-9]{8}"), newPassword);
        assertEquals(PasswordUtil.hash(newPassword), savedHash.getValue());
        assertTrue(savedHash.getValue().matches("[0-9a-f]{64}"));
    }
}

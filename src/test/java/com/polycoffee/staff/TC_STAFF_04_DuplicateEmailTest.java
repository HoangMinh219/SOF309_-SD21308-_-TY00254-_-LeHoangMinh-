package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.exception.DuplicateException;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;

/** TC_STAFF_04: tạo nhân viên với email đã tồn tại (khác hoa thường) bị từ chối. */
class TC_STAFF_04_DuplicateEmailTest {

    @Test
    @DisplayName("TC_STAFF_04: email STAFF1@polycoffee.com trùng staff1@polycoffee.com -> DuplicateException, không insert")
    void duplicateEmailIsRejected() {
        UserDAO userDAO = mock(UserDAO.class);
        when(userDAO.findByEmail("STAFF1@polycoffee.com"))
                .thenReturn(new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", "hash", false, true));
        UserService service = new UserService(userDAO, mock(BillDAO.class), mock(MailSender.class));
        User user = new User(null, "Nhân viên mới", "STAFF1@polycoffee.com", null, false, true);

        DuplicateException ex = assertThrows(DuplicateException.class, () -> service.create(user, "abc123"));

        assertEquals("Email đã được sử dụng", ex.getMessage());
        verify(userDAO).findByEmail("STAFF1@polycoffee.com");
        verify(userDAO, never()).insert(any());
    }
}

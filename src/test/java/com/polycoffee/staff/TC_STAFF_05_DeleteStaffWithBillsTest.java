package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;
import com.polycoffee.support.Web;

/** TC_STAFF_05: không cho xóa nhân viên đã có hóa đơn. */
class TC_STAFF_05_DeleteStaffWithBillsTest {

    @Test
    @DisplayName("TC_STAFF_05: nhân viên id=2 đã có 7 hóa đơn -> ValidationException, UserDAO.delete không được gọi")
    void staffWithBillsCannotBeDeleted() {
        UserDAO userDAO = mock(UserDAO.class);
        BillDAO billDAO = mock(BillDAO.class);
        when(userDAO.findById(2)).thenReturn(Web.staff(2));
        when(billDAO.countByUser(2)).thenReturn(7L);
        UserService service = new UserService(userDAO, billDAO, mock(MailSender.class));

        ValidationException ex = assertThrows(ValidationException.class, () -> service.delete(2));

        assertTrue(ex.getMessage().contains("Nhân viên đã có hóa đơn, không thể xóa"), ex.getMessage());
        verify(billDAO).countByUser(2);
        verify(userDAO, never()).delete(anyInt());
    }
}

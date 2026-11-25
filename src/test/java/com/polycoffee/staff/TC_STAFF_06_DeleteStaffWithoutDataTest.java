package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;
import com.polycoffee.support.Web;

/** TC_STAFF_06: xóa nhân viên chưa có hóa đơn thành công; không được thao tác trên tài khoản quản lý. */
class TC_STAFF_06_DeleteStaffWithoutDataTest {

    private final UserDAO userDAO = mock(UserDAO.class);
    private final BillDAO billDAO = mock(BillDAO.class);
    private final UserService service = new UserService(userDAO, billDAO, mock(MailSender.class));

    @Test
    @DisplayName("TC_STAFF_06: nhân viên id=3 chưa có hóa đơn -> xóa thành công, UserDAO.delete(3) đúng 1 lần")
    void staffWithoutBillsIsDeleted() {
        when(userDAO.findById(3)).thenReturn(Web.staff(3));
        when(billDAO.countByUser(3)).thenReturn(0L);

        assertDoesNotThrow(() -> service.delete(3));

        verify(billDAO).countByUser(3);
        verify(userDAO, times(1)).delete(3);
    }

    @Test
    @DisplayName("TC_STAFF_06: id là tài khoản quản lý -> ValidationException, không xóa")
    void managerAccountCannotBeDeleted() {
        when(userDAO.findById(1)).thenReturn(Web.manager());

        ValidationException ex = assertThrows(ValidationException.class, () -> service.delete(1));

        assertEquals("Không thể thao tác trên tài khoản quản lý", ex.getMessage());
        verify(userDAO, never()).delete(anyInt());
        verifyNoInteractions(billDAO);
    }
}

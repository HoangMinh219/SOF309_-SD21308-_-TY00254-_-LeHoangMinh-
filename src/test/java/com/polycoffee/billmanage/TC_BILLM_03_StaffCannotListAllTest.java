package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_03: nhân viên (manager=false) không được xem danh sách tất cả hóa đơn. */
class TC_BILLM_03_StaffCannotListAllTest {

    @Test
    @DisplayName("TC_BILLM_03: nhân viên gọi listAll -> ForbiddenException, BillDAO.findAll không được gọi")
    void staffGetsForbidden() {
        BillDAO billDAO = mock(BillDAO.class);
        BillService service = new BillService(billDAO, mock(BillDetailDAO.class), mock(DrinkDAO.class));

        assertThrows(ForbiddenException.class, () -> service.listAll(Web.staff(), 1));

        verify(billDAO, never()).findAll(anyInt(), anyInt());
        verify(billDAO, never()).countAll();
    }
}

package com.polycoffee.bill;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_11: nhân viên hủy phiếu OPEN của mình, status = CANCELLED và không có checkoutAt. */
class TC_BILL_11_CancelOpenBillTest {

    @Test
    @DisplayName("TC_BILL_11: cancel(42) -> updateStatus(42, 2 [CANCELLED], null) đúng 1 lần")
    void cancelSetsStatusCancelled() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        service.cancel(42L, staff);

        verify(billDAO, times(1)).updateStatus(42L, BillStatus.CANCELLED, null);
        verify(billDAO, times(1)).updateStatus(42L, 2, null);
    }
}

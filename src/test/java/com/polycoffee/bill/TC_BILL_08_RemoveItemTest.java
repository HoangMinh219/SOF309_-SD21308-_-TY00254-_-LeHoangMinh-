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
import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Entity.User;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_08: xóa một dòng đồ uống khỏi phiếu OPEN. */
class TC_BILL_08_RemoveItemTest {

    @Test
    @DisplayName("TC_BILL_08: removeItem(42, 1) -> BillDetailDAO.delete(42, 1) đúng 1 lần")
    void deletesLineOnce() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(new BillDetail(7L, 42L, 1, 25000, 0.0, 2));
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        service.removeItem(42L, 1, staff);

        verify(detailDAO, times(1)).delete(42L, 1);
    }
}

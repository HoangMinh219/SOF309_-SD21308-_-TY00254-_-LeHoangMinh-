package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.dto.BillLine;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.BillView;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_13: nhân viên khác không xem được phiếu của người khác; quản lý xem được; phiếu không tồn tại thì NotFound. */
class TC_BILL_13_OtherStaffBillForbiddenTest {

    private final BillDAO billDAO = mock(BillDAO.class);
    private final BillDetailDAO detailDAO = mock(BillDetailDAO.class);
    private final DrinkDAO drinkDAO = mock(DrinkDAO.class);
    private final BillService service = new BillService(billDAO, detailDAO, drinkDAO);

    private void givenBillOfStaff3() {
        when(billDAO.findSummaryById(50L))
                .thenReturn(new BillSummary(50L, 3, "Nhân viên 3", LocalDateTime.now(), null, 0, 25000));
    }

    @Test
    @DisplayName("TC_BILL_13: nhân viên id=2 xem phiếu của userId=3 -> ForbiddenException")
    void otherStaffForbidden() {
        givenBillOfStaff3();

        assertThrows(ForbiddenException.class, () -> service.getBill(50L, Web.staff(2)));
        // không lộ chi tiết phiếu của người khác
        verifyNoInteractions(detailDAO, drinkDAO);
    }

    @Test
    @DisplayName("TC_BILL_13: quản lý id=1 xem phiếu của nhân viên id=3 -> trả BillView")
    void managerCanView() {
        givenBillOfStaff3();
        List<BillLine> lines = List.of(new BillLine(1, "Cà phê sữa", 25000, 0.0, 1));
        when(detailDAO.findLinesByBill(50L)).thenReturn(lines);

        BillView view = service.getBill(50L, Web.manager());

        assertSame(lines, view.getLines());
        assertEquals(50L, view.getBill().getId());
        assertEquals(25000L, view.getTotal());
    }

    @Test
    @DisplayName("TC_BILL_13: chủ phiếu (userId=3) xem phiếu của mình -> trả BillView")
    void ownerCanView() {
        givenBillOfStaff3();
        when(detailDAO.findLinesByBill(50L)).thenReturn(List.of());

        BillView view = service.getBill(50L, Web.staff(3));

        assertEquals(50L, view.getBill().getId());
    }

    @Test
    @DisplayName("TC_BILL_13: phiếu không tồn tại -> NotFoundException")
    void missingBillNotFound() {
        when(billDAO.findSummaryById(999L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.getBill(999L, Web.staff()));
        verifyNoInteractions(detailDAO, drinkDAO);
    }
}

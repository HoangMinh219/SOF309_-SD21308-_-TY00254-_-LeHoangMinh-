package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_07: đổi số lượng một dòng trong phiếu OPEN; dòng không tồn tại thì NotFoundException. */
class TC_BILL_07_ChangeQuantityTest {

    private final BillDAO billDAO = mock(BillDAO.class);
    private final BillDetailDAO detailDAO = mock(BillDetailDAO.class);
    private final DrinkDAO drinkDAO = mock(DrinkDAO.class);
    private final User staff = Web.staff();
    private final BillService service = new BillService(billDAO, detailDAO, drinkDAO);

    private void givenOpenBill() {
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
    }

    @Test
    @DisplayName("TC_BILL_07: setQuantity(42, 1, 4) với dòng tồn tại -> updateQuantity(42, 1, 4)")
    void updatesExistingLine() {
        givenOpenBill();
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(new BillDetail(7L, 42L, 1, 25000, 0.0, 2));

        service.setQuantity(42L, 1, 4, staff);

        verify(detailDAO).updateQuantity(42L, 1, 4);
    }

    @Test
    @DisplayName("TC_BILL_07: setQuantity với drinkId=2 không có trong phiếu -> NotFoundException, không cập nhật")
    void missingLineThrowsNotFound() {
        givenOpenBill();
        when(detailDAO.findByBillAndDrink(42L, 2)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.setQuantity(42L, 2, 4, staff));

        verify(detailDAO, never()).updateQuantity(any(Long.class), any(Integer.class), any(Integer.class));
    }
}

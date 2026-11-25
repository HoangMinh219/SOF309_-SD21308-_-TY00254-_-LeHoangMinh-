package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_10: không thanh toán được phiếu chưa có đồ uống nào. */
class TC_BILL_10_PayEmptyBillTest {

    @Test
    @DisplayName("TC_BILL_10: pay phiếu rỗng -> ValidationException 'Hóa đơn chưa có đồ uống nào', không updateStatus")
    void payEmptyBillRejected() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        when(detailDAO.findLinesByBill(42L)).thenReturn(List.of());
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.pay(42L, staff));

        assertEquals("Hóa đơn chưa có đồ uống nào", ex.getMessage());
        verify(billDAO, never()).updateStatus(any(Long.class), any(Integer.class), any());
    }
}

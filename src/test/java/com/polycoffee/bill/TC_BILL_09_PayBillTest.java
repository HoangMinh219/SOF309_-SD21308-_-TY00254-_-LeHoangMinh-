package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillLine;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_09: thanh toán phiếu OPEN có chi tiết, chuyển status = PAID và ghi checkoutAt. */
class TC_BILL_09_PayBillTest {

    @Test
    @DisplayName("TC_BILL_09: pay(42) -> updateStatus(42, 1 [PAID], checkoutAt khác null) đúng 1 lần")
    void payClosesBillWithCheckoutTime() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        when(detailDAO.findLinesByBill(42L)).thenReturn(List.of(
                new BillLine(1, "Cà phê sữa", 25000, 0.0, 2),
                new BillLine(2, "Bạc xỉu", 30000, 0.1, 1)));
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);
        LocalDateTime before = LocalDateTime.now().minusSeconds(1);

        service.pay(42L, staff);

        ArgumentCaptor<LocalDateTime> checkout = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(billDAO, times(1)).updateStatus(eq(42L), eq(BillStatus.PAID), checkout.capture());
        // Tổng số lần ghi trạng thái cũng chỉ là 1 (không ghi thêm trạng thái khác)
        verify(billDAO, times(1)).updateStatus(anyLong(), anyInt(), any());
        assertEquals(1, BillStatus.PAID);
        assertNotNull(checkout.getValue());
        assertFalse(checkout.getValue().isBefore(before), "checkoutAt phải là thời điểm thanh toán");
        assertFalse(checkout.getValue().isAfter(LocalDateTime.now().plusSeconds(1)), "checkoutAt không ở tương lai");
    }
}

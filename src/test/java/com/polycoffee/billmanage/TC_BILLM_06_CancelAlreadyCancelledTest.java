package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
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
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_06: hủy hóa đơn đã hủy (status=2) -> ValidationException, không cập nhật trạng thái. */
class TC_BILLM_06_CancelAlreadyCancelledTest {

    @Test
    @DisplayName("TC_BILLM_06: hóa đơn status=2 -> ValidationException \"Hóa đơn đã được hủy trước đó\", updateStatus không được gọi")
    void cancellingCancelledBillFails() {
        BillDAO billDAO = mock(BillDAO.class);
        BillService service = new BillService(billDAO, mock(BillDetailDAO.class), mock(DrinkDAO.class));
        BillSummary bill = new BillSummary(42L, 2, "Trần Văn Nhân", LocalDateTime.of(2026, 1, 15, 10, 0),
                null, BillStatus.CANCELLED, 50000L);
        when(billDAO.findSummaryById(42L)).thenReturn(bill);

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.cancelByManager(42L, Web.manager()));

        assertEquals("Hóa đơn đã được hủy trước đó", ex.getMessage());
        verify(billDAO, never()).updateStatus(anyLong(), anyInt(), any());
    }
}

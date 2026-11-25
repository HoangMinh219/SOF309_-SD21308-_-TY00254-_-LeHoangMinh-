package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_05: quản lý hủy hóa đơn đang xử lý (0) hoặc đã thanh toán (1) -> updateStatus(42, 2, ...) đúng 1 lần. */
class TC_BILLM_05_CancelOpenOrPaidTest {

    @ParameterizedTest(name = "status ban đầu = {0}")
    @CsvSource({"0", "1"})
    @DisplayName("TC_BILLM_05: hủy hóa đơn status 0 hoặc 1 -> BillDAO.updateStatus(42, 2, ...) đúng 1 lần")
    void cancelsOpenOrPaidBill(int initialStatus) {
        BillDAO billDAO = mock(BillDAO.class);
        BillService service = new BillService(billDAO, mock(BillDetailDAO.class), mock(DrinkDAO.class));
        LocalDateTime checkout = initialStatus == BillStatus.PAID ? LocalDateTime.of(2026, 1, 15, 10, 30) : null;
        BillSummary bill = new BillSummary(42L, 2, "Trần Văn Nhân", LocalDateTime.of(2026, 1, 15, 10, 0),
                checkout, initialStatus, 50000L);
        when(billDAO.findSummaryById(42L)).thenReturn(bill);

        service.cancelByManager(42L, Web.manager());

        ArgumentCaptor<LocalDateTime> checkoutCaptor = ArgumentCaptor.forClass(LocalDateTime.class);
        verify(billDAO, times(1)).updateStatus(eq(42L), eq(BillStatus.CANCELLED), checkoutCaptor.capture());
        verify(billDAO, times(1)).updateStatus(anyLong(), anyInt(), any());
        assertEquals(2, BillStatus.CANCELLED);
        assertEquals(checkout, checkoutCaptor.getValue());
    }
}

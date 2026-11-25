package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_12: phiếu đã thanh toán (1) hoặc đã hủy (2) không thể add / update / remove / pay / cancel. */
class TC_BILL_12_EditClosedBillRejectedTest {

    @ParameterizedTest(name = "status={0}, thao tác={1}")
    @CsvSource({
            "1, add", "1, update", "1, remove", "1, pay", "1, cancel",
            "2, add", "2, update", "2, remove", "2, pay", "2, cancel"
    })
    @DisplayName("TC_BILL_12: phiếu đã đóng -> ValidationException 'không thể chỉnh sửa', không DAO ghi nào được gọi")
    void closedBillRejectsEveryWrite(int status, String operation) {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L)).thenReturn(
                new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), LocalDateTime.now(), status, 50000));
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        ValidationException ex = assertThrows(ValidationException.class, () -> {
            switch (operation) {
                case "add": service.addItem(42L, 1, 2, staff); break;
                case "update": service.setQuantity(42L, 1, 2, staff); break;
                case "remove": service.removeItem(42L, 1, staff); break;
                case "pay": service.pay(42L, staff); break;
                case "cancel": service.cancel(42L, staff); break;
                default: throw new IllegalArgumentException(operation);
            }
        });

        assertTrue(ex.getMessage().contains("không thể chỉnh sửa"), ex.getMessage());
        assertTrue(ex.getMessage().contains(BillStatus.label(status)), ex.getMessage());
        // Chỉ được phép đọc phiếu để kiểm tra trạng thái, không ghi gì.
        verify(billDAO).findSummaryById(42L);
        verifyNoMoreInteractions(billDAO, detailDAO, drinkDAO);
    }
}

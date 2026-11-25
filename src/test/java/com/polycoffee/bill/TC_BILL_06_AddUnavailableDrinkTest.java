package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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
import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_06: thêm đồ uống đã ngừng bán hoặc không tồn tại vào phiếu bị từ chối. */
class TC_BILL_06_AddUnavailableDrinkTest {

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
    @DisplayName("TC_BILL_06: drinkId=9 ngừng bán -> ValidationException có chữ 'đã ngừng bán', không insert")
    void unavailableDrinkRejected() {
        givenOpenBill();
        when(drinkDAO.findById(9)).thenReturn(new Drink(9, "Sinh tố bơ", "x.jpg", 40000, 0.0, false, 3));

        ValidationException ex = assertThrows(ValidationException.class, () -> service.addItem(42L, 9, 1, staff));

        assertTrue(ex.getMessage().contains("đã ngừng bán"), ex.getMessage());
        verify(detailDAO, never()).insert(any(BillDetail.class));
        verify(detailDAO, never()).updateQuantity(any(Long.class), any(Integer.class), any(Integer.class));
    }

    @Test
    @DisplayName("TC_BILL_06: drinkId=999 không tồn tại -> NotFoundException, không insert")
    void missingDrinkRejected() {
        givenOpenBill();
        when(drinkDAO.findById(999)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.addItem(42L, 999, 1, staff));

        verify(detailDAO, never()).insert(any(BillDetail.class));
        verify(detailDAO, never()).updateQuantity(any(Long.class), any(Integer.class), any(Integer.class));
    }
}

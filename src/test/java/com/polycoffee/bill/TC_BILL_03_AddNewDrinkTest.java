package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_03: thêm đồ uống chưa có vào phiếu OPEN, lưu giá và giảm giá tại thời điểm bán. */
class TC_BILL_03_AddNewDrinkTest {

    @Test
    @DisplayName("TC_BILL_03: addItem(42, 1, 2) -> insert BillDetail với unitPrice=29000, discount=0.1, quantity=2")
    void insertsLineWithSnapshotPrice() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        when(drinkDAO.findById(1)).thenReturn(new Drink(1, "Bạc xỉu", "b.jpg", 29000, 0.1, true, 1));
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(null);
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        service.addItem(42L, 1, 2, staff);

        ArgumentCaptor<BillDetail> captor = ArgumentCaptor.forClass(BillDetail.class);
        verify(detailDAO).insert(captor.capture());
        BillDetail saved = captor.getValue();
        assertEquals(42L, saved.getBillId());
        assertEquals(1, saved.getDrinkId());
        assertEquals(29000L, saved.getUnitPrice());
        assertEquals(0.1, saved.getDiscount(), 1e-9);
        assertEquals(2, saved.getQuantity());
        verify(detailDAO, never()).updateQuantity(any(Long.class), any(Integer.class), any(Integer.class));
    }
}

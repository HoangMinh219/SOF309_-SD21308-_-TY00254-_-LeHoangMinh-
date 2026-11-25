package com.polycoffee.bill;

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
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_04: thêm đồ uống đã có trong phiếu thì cộng dồn số lượng, không tạo dòng trùng. */
class TC_BILL_04_AddExistingDrinkMergesQuantityTest {

    @Test
    @DisplayName("TC_BILL_04: dòng có quantity=2, addItem(42, 1, 3) -> updateQuantity(42, 1, 5), không insert")
    void mergesQuantityIntoExistingLine() {
        BillDAO billDAO = mock(BillDAO.class);
        BillDetailDAO detailDAO = mock(BillDetailDAO.class);
        DrinkDAO drinkDAO = mock(DrinkDAO.class);
        User staff = Web.staff();
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
        when(drinkDAO.findById(1)).thenReturn(new Drink(1, "Bạc xỉu", "b.jpg", 29000, 0.1, true, 1));
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(new BillDetail(7L, 42L, 1, 29000, 0.1, 2));
        BillService service = new BillService(billDAO, detailDAO, drinkDAO);

        service.addItem(42L, 1, 3, staff);

        verify(detailDAO).updateQuantity(42L, 1, 5);
        verify(detailDAO, never()).insert(any(BillDetail.class));
    }
}

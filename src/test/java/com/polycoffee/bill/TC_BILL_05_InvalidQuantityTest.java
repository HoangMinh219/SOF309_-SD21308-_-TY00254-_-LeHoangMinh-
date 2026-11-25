package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILL_05: số lượng &lt; 1 bị từ chối ở addItem và setQuantity; số lượng 1 (biên dưới) hợp lệ. */
class TC_BILL_05_InvalidQuantityTest {

    private final BillDAO billDAO = mock(BillDAO.class);
    private final BillDetailDAO detailDAO = mock(BillDetailDAO.class);
    private final DrinkDAO drinkDAO = mock(DrinkDAO.class);
    private final User staff = Web.staff();
    private final BillService service = new BillService(billDAO, detailDAO, drinkDAO);

    private void givenOpenBill() {
        when(billDAO.findSummaryById(42L))
                .thenReturn(new BillSummary(42L, staff.getId(), "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0));
    }

    @ParameterizedTest(name = "addItem quantity={0}")
    @CsvSource({"0", "-1", "-100"})
    @DisplayName("TC_BILL_05: addItem với quantity < 1 -> ValidationException 'Số lượng phải lớn hơn 0', DAO không được gọi")
    void addItemRejectsQuantityBelowOne(int quantity) {
        givenOpenBill();

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.addItem(42L, 1, quantity, staff));

        assertEquals("Số lượng phải lớn hơn 0", ex.getMessage());
        verifyNoInteractions(billDAO, detailDAO, drinkDAO);
    }

    @ParameterizedTest(name = "setQuantity quantity={0}")
    @CsvSource({"0", "-1", "-100"})
    @DisplayName("TC_BILL_05: setQuantity với quantity < 1 -> ValidationException 'Số lượng phải lớn hơn 0', DAO không được gọi")
    void setQuantityRejectsQuantityBelowOne(int quantity) {
        givenOpenBill();

        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.setQuantity(42L, 1, quantity, staff));

        assertEquals("Số lượng phải lớn hơn 0", ex.getMessage());
        verifyNoInteractions(billDAO, detailDAO, drinkDAO);
    }

    @Test
    @DisplayName("TC_BILL_05: addItem với quantity = 1 (biên dưới) được chấp nhận")
    void addItemAcceptsQuantityOne() {
        givenOpenBill();
        when(drinkDAO.findById(1)).thenReturn(new Drink(1, "Cà phê", "a.jpg", 25000, 0.0, true, 1));
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(null);

        service.addItem(42L, 1, 1, staff);

        ArgumentCaptor<BillDetail> captor = ArgumentCaptor.forClass(BillDetail.class);
        verify(detailDAO).insert(captor.capture());
        assertEquals(1, captor.getValue().getQuantity());
        assertEquals(1, captor.getValue().getDrinkId());
        assertEquals(42L, captor.getValue().getBillId());
    }

    @Test
    @DisplayName("TC_BILL_05: setQuantity với quantity = 1 (biên dưới) được chấp nhận")
    void setQuantityAcceptsQuantityOne() {
        givenOpenBill();
        when(detailDAO.findByBillAndDrink(42L, 1)).thenReturn(new BillDetail(7L, 42L, 1, 25000, 0.0, 3));

        service.setQuantity(42L, 1, 1, staff);

        verify(detailDAO).updateQuantity(42L, 1, 1);
    }
}

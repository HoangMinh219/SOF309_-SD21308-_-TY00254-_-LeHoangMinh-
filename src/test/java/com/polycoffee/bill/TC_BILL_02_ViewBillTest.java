package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillController;
import com.polycoffee.dto.BillLine;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.BillView;
import com.polycoffee.service.BillService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_BILL_02: xem phiếu (action=view) đặt attribute bill, drinks và forward tới detail.jsp. */
class TC_BILL_02_ViewBillTest {

    @Test
    @DisplayName("TC_BILL_02: GET ?action=view&id=42 -> attribute bill + drinks (3), forward staff/bill/detail.jsp")
    void viewShowsBillAndAvailableDrinks() throws Exception {
        BillService billService = mock(BillService.class);
        DrinkService drinkService = mock(DrinkService.class);
        User staff = Web.staff();
        BillSummary summary = new BillSummary(42L, 2, "Trần Văn Nhân", null, null, 0, 25000);
        BillView view = new BillView(summary, List.of(new BillLine(1, "Cà phê sữa", 25000, 0.0, 1)));
        List<Drink> drinks = List.of(
                new Drink(1, "Cà phê sữa", "a.jpg", 25000, 0.0, true, 1),
                new Drink(2, "Bạc xỉu", "b.jpg", 30000, 0.1, true, 1),
                new Drink(3, "Trà đào", "c.jpg", 35000, 0.0, true, 2));
        when(billService.getBill(42L, staff)).thenReturn(view);
        when(drinkService.findAvailable()).thenReturn(drinks);
        Web web = Web.get("/staff/bills", "action", "view", "id", "42").loginAs(staff);

        web.run(new BillController(billService, drinkService));

        BillView shownBill = web.attr("bill");
        List<Drink> shownDrinks = web.attr("drinks");
        assertSame(view, shownBill);
        assertSame(drinks, shownDrinks);
        assertEquals(3, shownDrinks.size());
        verify(billService).getBill(42L, staff);
        verify(drinkService).findAvailable();
        assertEquals("/WEB-INF/views/staff/bill/detail.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }
}

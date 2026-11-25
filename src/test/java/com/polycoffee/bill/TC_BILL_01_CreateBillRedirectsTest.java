package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillController;
import com.polycoffee.service.BillService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_BILL_01: nhân viên tạo phiếu mới (action=create), controller gọi createBill và redirect tới phiếu vừa tạo. */
class TC_BILL_01_CreateBillRedirectsTest {

    @Test
    @DisplayName("TC_BILL_01: POST /staff/bills action=create -> createBill(user), redirect ?action=view&id=42")
    void createRedirectsToNewBill() throws Exception {
        BillService billService = mock(BillService.class);
        DrinkService drinkService = mock(DrinkService.class);
        User staff = Web.staff();
        when(billService.createBill(staff)).thenReturn(42L);
        Web web = Web.post("/staff/bills", "action", "create").loginAs(staff);

        web.run(new BillController(billService, drinkService));

        verify(billService).createBill(staff);
        assertEquals("/polycoffee/staff/bills?action=view&id=42", web.redirectedTo());
        assertEquals("Đã tạo phiếu bán hàng #42", web.sessionAttr("flash"));
        assertNull(web.forwardedTo());
        assertNull(web.errorStatus());
    }
}

package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillManageController;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_04: BillManageController.doPost action=cancel gọi cancelByManager, flash, redirect về trang chi tiết. */
class TC_BILLM_04_CancelBillControllerTest {

    @Test
    @DisplayName("TC_BILLM_04: action=cancel, id=42 -> cancelByManager(42, manager), flash, redirect view&id=42")
    void cancelRedirectsToDetail() throws Exception {
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Web web = Web.post("/manager/bills", "action", "cancel", "id", "42").loginAs(manager);

        web.run(new BillManageController(billService));

        verify(billService).cancelByManager(42L, manager);
        String flash = web.sessionAttr("flash");
        assertEquals("Đã hủy hóa đơn #42", flash);
        assertNull(web.sessionAttr("flashError"));
        assertEquals("/polycoffee/manager/bills?action=view&id=42", web.redirectedTo());
        assertNull(web.errorStatus());
    }

    @Test
    @DisplayName("TC_BILLM_04: action sai -> sendError(400), không hủy, không redirect")
    void invalidActionReturns400() throws Exception {
        BillService billService = mock(BillService.class);
        Web web = Web.post("/manager/bills", "action", "delete", "id", "42").loginAs(Web.manager());

        web.run(new BillManageController(billService));

        assertEquals(400, web.errorStatus());
        verify(billService, never()).cancelByManager(anyLong(), any(User.class));
        verifyNoInteractions(billService);
        assertNull(web.sessionAttr("flash"));
        assertNull(web.redirectedTo());
    }
}

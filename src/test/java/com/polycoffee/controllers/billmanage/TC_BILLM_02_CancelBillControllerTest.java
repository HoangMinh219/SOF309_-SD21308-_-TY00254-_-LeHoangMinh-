package com.polycoffee.controllers.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillManageController;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_02: quản lý hủy đơn hàng. */
class TC_BILLM_02_CancelBillControllerTest {

    @Test
    @DisplayName("TC_BILLM_02: POST action=cancel&id=42 -> cancelByManager(42, manager), redirect về chi tiết hóa đơn")
    void cancelBillRedirectsToDetail() throws Exception {
        // Chuẩn bị
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Web web = Web.post("/manager/bills", "action", "cancel", "id", "42").loginAs(manager);

        // Thực hiện
        web.run(new BillManageController(billService));

        // Kiểm tra
        verify(billService).cancelByManager(42L, manager);
        assertEquals("Đã hủy hóa đơn #42", web.sessionAttr("flash"));
        assertEquals("/polycoffee/manager/bills?action=view&id=42", web.redirectedTo());
    }

    @Test
    @DisplayName("TC_BILLM_02: action không hợp lệ -> HTTP 400")
    void unknownActionGives400() throws Exception {
        // Chuẩn bị
        Web web = Web.post("/manager/bills", "action", "xoa-het", "id", "42").loginAs(Web.manager());

        // Thực hiện
        web.run(new BillManageController(mock(BillService.class)));

        // Kiểm tra
        assertEquals(400, web.errorStatus());
    }
}

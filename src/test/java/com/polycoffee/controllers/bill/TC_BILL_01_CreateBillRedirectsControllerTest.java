package com.polycoffee.controllers.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

/** TC_BILL_01: nhân viên bấm "Tạo phiếu" -> tạo hóa đơn mới và chuyển tới trang chi tiết phiếu. */
class TC_BILL_01_CreateBillRedirectsControllerTest {

    @Test
    @DisplayName("TC_BILL_01: POST action=create -> createBill(user), redirect ?action=view&id=42")
    void createBillRedirectsToDetail() throws Exception {
        // Chuẩn bị
        BillService billService = mock(BillService.class);
        User staff = Web.staff();
        when(billService.createBill(staff)).thenReturn(42L);
        Web web = Web.post("/staff/bills", "action", "create").loginAs(staff);

        // Thực hiện
        web.run(new BillController(billService, mock(DrinkService.class)));

        // Kiểm tra
        verify(billService).createBill(staff);
        assertEquals("Đã tạo phiếu bán hàng #42", web.sessionAttr("flash"));
        assertEquals("/polycoffee/staff/bills?action=view&id=42", web.redirectedTo());
    }
}

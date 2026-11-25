package com.polycoffee.controllers.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillController;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.BillView;
import com.polycoffee.service.BillService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_BILL_02: xem phiếu bán hàng -> có hóa đơn và danh sách đồ uống đang bán để thêm vào phiếu. */
class TC_BILL_02_ViewBillControllerTest {

    @Test
    @DisplayName("TC_BILL_02: GET ?action=view&id=42 -> đặt bill, drinks và forward detail.jsp")
    void viewBillShowsDetailPage() throws Exception {
        // Chuẩn bị
        BillService billService = mock(BillService.class);
        DrinkService drinkService = mock(DrinkService.class);
        User staff = Web.staff();
        BillView bill = new BillView(new BillSummary(42L, 2, "Trần Văn Nhân", LocalDateTime.now(), null, 0, 0), List.of());
        when(billService.getBill(42L, staff)).thenReturn(bill);
        when(drinkService.findAvailable()).thenReturn(List.of(new Drink(1, "Cà phê đen", null, 20000, 0, true, 1)));
        Web web = Web.get("/staff/bills", "action", "view", "id", "42").loginAs(staff);

        // Thực hiện
        web.run(new BillController(billService, drinkService));

        // Kiểm tra
        assertEquals(bill, web.attr("bill"));
        assertEquals(1, web.<List<Drink>>attr("drinks").size());
        assertEquals("/WEB-INF/views/staff/bill/detail.jsp", web.forwardedTo());
        assertNull(web.redirectedTo());
    }
}

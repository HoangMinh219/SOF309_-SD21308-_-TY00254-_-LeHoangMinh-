package com.polycoffee.controllers.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillManageController;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.Page;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_01: quản lý xem danh sách tất cả hóa đơn (phân trang 10 dòng/trang). */
class TC_BILLM_01_ListAllBillsControllerTest {

    @Test
    @DisplayName("TC_BILLM_01: GET ?page=2 -> listAll(manager, 2), đặt attribute page, forward list.jsp")
    void listBillsOfRequestedPage() throws Exception {
        // Chuẩn bị
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Page<BillSummary> page = new Page<>(List.of(), 2, 10, 23);
        when(billService.listAll(manager, 2)).thenReturn(page);
        Web web = Web.get("/manager/bills", "page", "2").loginAs(manager);

        // Thực hiện
        web.run(new BillManageController(billService));

        // Kiểm tra
        verify(billService).listAll(manager, 2);
        assertEquals(page, web.attr("page"));
        assertEquals("/WEB-INF/views/manager/bill/list.jsp", web.forwardedTo());
    }

    @Test
    @DisplayName("TC_BILLM_01: không có tham số page -> mặc định trang 1")
    void defaultPageIsOne() throws Exception {
        // Chuẩn bị
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Web web = Web.get("/manager/bills").loginAs(manager);

        // Thực hiện
        web.run(new BillManageController(billService));

        // Kiểm tra
        verify(billService).listAll(manager, 1);
        assertEquals("/WEB-INF/views/manager/bill/list.jsp", web.forwardedTo());
    }
}

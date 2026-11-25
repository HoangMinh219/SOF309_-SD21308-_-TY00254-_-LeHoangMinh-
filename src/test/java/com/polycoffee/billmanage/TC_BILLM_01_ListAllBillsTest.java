package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillManageController;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.Page;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_01: quản lý xem danh sách tất cả hóa đơn (có page=2 và không có tham số page). */
class TC_BILLM_01_ListAllBillsTest {

    private static final String LIST_VIEW = "/WEB-INF/views/manager/bill/list.jsp";

    @Test
    @DisplayName("TC_BILLM_01: page=2 -> listAll(manager, 2), đặt attribute page, forward list.jsp")
    void pageTwoIsPassedToService() throws Exception {
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Page<BillSummary> page = new Page<>(Collections.emptyList(), 2, 10, 23);
        when(billService.listAll(manager, 2)).thenReturn(page);
        Web web = Web.get("/manager/bills", "page", "2").loginAs(manager);

        web.run(new BillManageController(billService));

        verify(billService).listAll(manager, 2);
        assertSame(page, web.attr("page"));
        assertEquals(LIST_VIEW, web.forwardedTo());
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
    }

    @Test
    @DisplayName("TC_BILLM_01: không có tham số page -> mặc định page=1, forward list.jsp")
    void missingPageDefaultsToOne() throws Exception {
        BillService billService = mock(BillService.class);
        User manager = Web.manager();
        Page<BillSummary> page = new Page<>(Collections.emptyList(), 1, 10, 5);
        when(billService.listAll(manager, 1)).thenReturn(page);
        Web web = Web.get("/manager/bills").loginAs(manager);

        web.run(new BillManageController(billService));

        verify(billService).listAll(manager, 1);
        assertNotNull(web.attr("page"));
        assertSame(page, web.attr("page"));
        assertEquals(LIST_VIEW, web.forwardedTo());
    }
}

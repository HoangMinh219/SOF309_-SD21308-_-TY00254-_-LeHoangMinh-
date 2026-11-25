package com.polycoffee.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillController;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_BILL_14: lỗi khi thêm đồ uống: Validation -> flashError + redirect; Forbidden -> 403; NotFound -> 404. */
class TC_BILL_14_AddItemErrorFlashesAndRedirectsTest {

    private final BillService billService = mock(BillService.class);
    private final DrinkService drinkService = mock(DrinkService.class);
    private final User staff = Web.staff();

    private Web postAdd() {
        return Web.post("/staff/bills", "action", "add", "id", "42", "drinkId", "1", "quantity", "0").loginAs(staff);
    }

    @Test
    @DisplayName("TC_BILL_14: ValidationException -> lưu flashError trong session, redirect về ?action=view&id=42")
    void validationErrorFlashedThenRedirect() throws Exception {
        doThrow(new ValidationException("Số lượng phải lớn hơn 0")).when(billService).addItem(42L, 1, 0, staff);
        Web web = postAdd();

        web.run(new BillController(billService, drinkService));

        verify(billService).addItem(42L, 1, 0, staff);
        assertEquals("Số lượng phải lớn hơn 0", web.sessionAttr("flashError"));
        assertEquals("/polycoffee/staff/bills?action=view&id=42", web.redirectedTo());
        assertNull(web.errorStatus());
        assertNull(web.forwardedTo());
    }

    @Test
    @DisplayName("TC_BILL_14: ForbiddenException -> sendError(403), không redirect")
    void forbiddenSendsError403() throws Exception {
        doThrow(new ForbiddenException("Bạn không có quyền với hóa đơn này")).when(billService).addItem(42L, 1, 0, staff);
        Web web = postAdd();

        web.run(new BillController(billService, drinkService));

        assertEquals(403, web.errorStatus());
        assertNull(web.sessionAttr("flashError"));
        assertNull(web.redirectedTo());
    }

    @Test
    @DisplayName("TC_BILL_14: NotFoundException -> sendError(404), không redirect")
    void notFoundSendsError404() throws Exception {
        doThrow(new NotFoundException("Không tìm thấy hóa đơn #42")).when(billService).addItem(42L, 1, 0, staff);
        Web web = postAdd();

        web.run(new BillController(billService, drinkService));

        assertEquals(404, web.errorStatus());
        assertNull(web.sessionAttr("flashError"));
        assertNull(web.redirectedTo());
    }
}

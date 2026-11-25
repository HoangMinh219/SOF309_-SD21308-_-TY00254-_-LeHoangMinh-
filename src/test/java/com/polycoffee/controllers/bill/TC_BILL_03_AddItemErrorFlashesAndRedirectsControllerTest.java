package com.polycoffee.controllers.bill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.bill.BillController;
import com.polycoffee.exception.DataAccessException;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;
import com.polycoffee.service.DrinkService;
import com.polycoffee.support.Web;

/** TC_BILL_03: thêm đồ uống vào phiếu gặp lỗi -> Controller xử lý đúng từng loại ngoại lệ của Service. */
class TC_BILL_03_AddItemErrorFlashesAndRedirectsControllerTest {
    private BillService billService;
    private BillController controller;
    private User staff;
    private Web web;

    @BeforeEach
    void setUp() {
        billService = mock(BillService.class);
        controller = new BillController(billService, mock(DrinkService.class));
        staff = Web.staff();
        web = Web.post("/staff/bills", "action", "add", "id", "42", "drinkId", "1", "quantity", "0").loginAs(staff);
    }

    @Test
    @DisplayName("TC_BILL_03: ValidationException -> lưu flashError, redirect về phiếu #42")
    void validationErrorIsFlashedThenRedirected() throws Exception {
        doThrow(new ValidationException("Số lượng phải lớn hơn 0")).when(billService).addItem(42L, 1, 0, staff);

        web.run(controller);

        assertEquals("Số lượng phải lớn hơn 0", web.sessionAttr("flashError"));
        assertEquals("/polycoffee/staff/bills?action=view&id=42", web.redirectedTo());
    }

    @Test
    @DisplayName("TC_BILL_03: ForbiddenException -> HTTP 403")
    void forbiddenGives403() throws Exception {
        doThrow(new ForbiddenException("Bạn không có quyền")).when(billService).addItem(42L, 1, 0, staff);

        web.run(controller);

        assertEquals(403, web.errorStatus());
    }

    @Test
    @DisplayName("TC_BILL_03: NotFoundException -> HTTP 404")
    void notFoundGives404() throws Exception {
        doThrow(new NotFoundException("Không tìm thấy đồ uống")).when(billService).addItem(42L, 1, 0, staff);

        web.run(controller);

        assertEquals(404, web.errorStatus());
    }

    @Test
    @DisplayName("TC_BILL_03: lỗi hệ thống DataAccessException không bị nuốt, ném ra ngoài (container trả HTTP 500)")
    void systemErrorIsPropagated() {
        doThrow(new DataAccessException("Mất kết nối CSDL", new RuntimeException()))
                .when(billService).addItem(42L, 1, 0, staff);

        assertThrows(DataAccessException.class, () -> web.run(controller));
    }
}

package com.polycoffee.controllers.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.staff.StaffController;
import com.polycoffee.dto.Page;
import com.polycoffee.service.UserService;
import com.polycoffee.support.Web;

/** TC_STAFF_01: tìm kiếm nhân viên theo tên, email, trạng thái + phân trang. */
class TC_STAFF_01_SearchStaffControllerTest {

    @Test
    @DisplayName("TC_STAFF_01: có đủ bộ lọc -> search đúng tham số, forward list.jsp")
    void searchWithFilters() throws Exception {
        // Chuẩn bị
        UserService service = mock(UserService.class);
        Page<User> page = new Page<>(List.of(Web.staff()), 1, Page.DEFAULT_SIZE, 1);
        when(service.search("Nhân", "staff1", true, 1)).thenReturn(page);
        Web web = Web.get("/manager/staff", "name", "Nhân", "email", "staff1", "enabled", "true", "page", "1");
        // Thực hiện
        web.run(new StaffController(service));
        // Kiểm tra
        verify(service).search("Nhân", "staff1", true, 1);
        assertEquals(page, web.attr("page"));
        assertEquals("/WEB-INF/views/manager/staff/list.jsp", web.forwardedTo());
    }

    @Test
    @DisplayName("TC_STAFF_01: không có tham số -> search(\"\", \"\", null, 1), forward list.jsp")
    void searchWithoutParams() throws Exception {
        // Chuẩn bị
        UserService service = mock(UserService.class);
        Web web = Web.get("/manager/staff");
        // Thực hiện
        web.run(new StaffController(service));
        // Kiểm tra
        verify(service).search("", "", null, 1);
        assertEquals("/WEB-INF/views/manager/staff/list.jsp", web.forwardedTo());
    }
}

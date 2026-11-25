package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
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

/** TC_STAFF_01: tìm kiếm nhân viên theo tên, email, trạng thái + phân trang; không tham số thì dùng giá trị mặc định. */
class TC_STAFF_01_SearchStaffTest {

    private static final String LIST_VIEW = "/WEB-INF/views/manager/staff/list.jsp";

    @Test
    @DisplayName("TC_STAFF_01: đủ bộ lọc name=Nhân, email=staff1, enabled=true, page=1 -> search đúng tham số, forward list.jsp")
    void searchWithAllFilters() throws Exception {
        UserService service = mock(UserService.class);
        Page<User> result = new Page<>(List.of(Web.staff()), 1, Page.DEFAULT_SIZE, 1);
        when(service.search("Nhân", "staff1", true, 1)).thenReturn(result);
        Web web = Web.get("/manager/staff", "name", "Nhân", "email", "staff1", "enabled", "true", "page", "1");

        web.run(new StaffController(service));

        verify(service).search("Nhân", "staff1", true, 1);
        assertSame(result, web.<Page<User>>attr("page"));
        assertEquals("Nhân", web.attr("name"));
        assertEquals("staff1", web.attr("email"));
        assertEquals(Boolean.TRUE, web.attr("enabled"));
        assertEquals("name=Nh%C3%A2n&email=staff1&enabled=true&", web.attr("query"));
        assertEquals(LIST_VIEW, web.forwardedTo());
        assertNull(web.redirectedTo());
    }

    @Test
    @DisplayName("TC_STAFF_01: không có tham số -> search(\"\", \"\", null, 1), query rỗng, forward list.jsp")
    void searchWithoutParams() throws Exception {
        UserService service = mock(UserService.class);
        Page<User> result = new Page<>(List.of(), 1, Page.DEFAULT_SIZE, 0);
        when(service.search("", "", null, 1)).thenReturn(result);
        Web web = Web.get("/manager/staff");

        web.run(new StaffController(service));

        verify(service).search("", "", null, 1);
        assertSame(result, web.<Page<User>>attr("page"));
        assertEquals("", web.attr("query"));
        assertNull(web.attr("enabled"));
        assertEquals(LIST_VIEW, web.forwardedTo());
    }
}

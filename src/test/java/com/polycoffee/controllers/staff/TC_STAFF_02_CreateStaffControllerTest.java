package com.polycoffee.controllers.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.staff.StaffController;
import com.polycoffee.service.UserService;
import com.polycoffee.support.Web;

/** TC_STAFF_02: thêm nhân viên mới thành công rồi redirect về danh sách. */
class TC_STAFF_02_CreateStaffControllerTest {

    @Test
    @DisplayName("TC_STAFF_02: thêm nhân viên hợp lệ -> gọi create, redirect /polycoffee/manager/staff")
    void createStaff() throws Exception {
        // Chuẩn bị
        UserService service = mock(UserService.class);
        Web web = Web.post("/manager/staff", "action", "save", "id", "", "fullname", "Nguyễn An",
                "email", "an@polycoffee.com", "password", "abc123", "enabled", "true");
        web.loginAs(Web.manager());
        // Thực hiện
        web.run(new StaffController(service));
        // Kiểm tra
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(service).create(captor.capture(), eq("abc123"));
        assertEquals("Nguyễn An", captor.getValue().getFullname());
        assertEquals("an@polycoffee.com", captor.getValue().getEmail());
        assertFalse(captor.getValue().isManager());
        assertTrue(captor.getValue().isEnabled());
        assertEquals("/polycoffee/manager/staff", web.redirectedTo());
    }
}

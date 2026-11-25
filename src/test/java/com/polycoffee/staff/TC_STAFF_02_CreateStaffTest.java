package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.User;
import com.polycoffee.controller.staff.StaffController;
import com.polycoffee.service.UserService;
import com.polycoffee.support.Web;


/** TC_STAFF_02: thêm nhân viên mới (action=save, id rỗng) thành công rồi redirect về danh sách. */
class TC_STAFF_02_CreateStaffTest {

    @Test
    @DisplayName("TC_STAFF_02: thêm nhân viên hợp lệ -> create(User, \"abc123\"), redirect /polycoffee/manager/staff")
    void createStaffRedirectsToList() throws Exception {
        UserService service = mock(UserService.class);
        Web web = Web.post("/manager/staff", "action", "save", "id", "",
                "fullname", "Nguyễn An", "email", "an@polycoffee.com", "password", "abc123", "enabled", "true");
        web.loginAs(Web.manager());

        web.run(new StaffController(service));

        ArgumentCaptor<User> user = ArgumentCaptor.forClass(User.class);
        verify(service).create(user.capture(), eq("abc123"));
        assertNull(user.getValue().getId());
        assertEquals("Nguyễn An", user.getValue().getFullname());
        assertEquals("an@polycoffee.com", user.getValue().getEmail());
        assertFalse(user.getValue().isManager());
        assertTrue(user.getValue().isEnabled());
        verify(service, never()).update(any());
        assertEquals("/polycoffee/manager/staff", web.redirectedTo());
        assertNull(web.forwardedTo());
        assertEquals("Đã thêm nhân viên", web.sessionAttr("flash"));
    }
}

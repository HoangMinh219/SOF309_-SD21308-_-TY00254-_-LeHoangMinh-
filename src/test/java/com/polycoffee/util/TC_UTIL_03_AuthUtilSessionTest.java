package com.polycoffee.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.User;
import com.polycoffee.Util.AuthUtil;
import com.polycoffee.support.Web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** TC_UTIL_03: AuthUtil lưu/đọc người dùng trong session, phân biệt quản lý, nhân viên và chưa đăng nhập. */
class TC_UTIL_03_AuthUtilSessionTest {

    @Test
    @DisplayName("TC_UTIL_03: setUser lưu user vào session với khóa \"user\"")
    void setUserStoresUserUnderUserKey() {
        Web web = Web.get("/x");
        User manager = Web.manager();

        AuthUtil.setUser(web.req, manager);

        ArgumentCaptor<Object> value = ArgumentCaptor.forClass(Object.class);
        verify(web.session).setAttribute(org.mockito.ArgumentMatchers.eq("user"), value.capture());
        assertSame(manager, value.getValue());
        assertSame(manager, AuthUtil.getUser(web.req));
    }

    @Test
    @DisplayName("TC_UTIL_03: setUser khi đã có session -> đổi session id (chống session fixation)")
    void setUserChangesSessionIdWhenSessionExists() {
        Web web = Web.get("/x").loginAs(Web.staff());

        User manager = Web.manager();

        AuthUtil.setUser(web.req, manager);

        verify(web.req).changeSessionId();
        verify(web.session).setAttribute("user", manager);
        assertTrue(AuthUtil.isManager(web.req));
    }

    @Test
    @DisplayName("TC_UTIL_03: setUser khi chưa có session -> tạo session mới, không gọi changeSessionId")
    void setUserCreatesSessionWhenAbsent() {
        Web web = Web.get("/x");

        AuthUtil.setUser(web.req, Web.staff());

        verify(web.req, never()).changeSessionId();
        verify(web.req).getSession(true);
    }

    @Test
    @DisplayName("TC_UTIL_03: User quản lý -> isAuthenticated = true, isManager = true")
    void managerIsAuthenticatedAndManager() {
        Web web = Web.get("/x").loginAs(Web.manager());

        assertSame(web.session.getAttribute("user"), AuthUtil.getUser(web.req));
        assertTrue(AuthUtil.isAuthenticated(web.req));
        assertTrue(AuthUtil.isManager(web.req));
    }

    @Test
    @DisplayName("TC_UTIL_03: User nhân viên -> isAuthenticated = true, isManager = false")
    void staffIsAuthenticatedButNotManager() {
        Web web = Web.get("/x").loginAs(Web.staff());

        assertTrue(AuthUtil.isAuthenticated(web.req));
        assertFalse(AuthUtil.isManager(web.req));
    }

    @Test
    @DisplayName("TC_UTIL_03: không có session -> getUser = null, isAuthenticated = false, isManager = false")
    void noSessionMeansAnonymous() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getSession(false)).thenReturn(null);

        assertNull(AuthUtil.getUser(req));
        assertFalse(AuthUtil.isAuthenticated(req));
        assertFalse(AuthUtil.isManager(req));
    }

    @Test
    @DisplayName("TC_UTIL_03: có session nhưng chưa có thuộc tính user -> coi như chưa đăng nhập")
    void sessionWithoutUserMeansAnonymous() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(null);

        assertNull(AuthUtil.getUser(req));
        assertFalse(AuthUtil.isAuthenticated(req));
        assertFalse(AuthUtil.isManager(req));
    }

    @Test
    @DisplayName("TC_UTIL_03: clear gọi session.invalidate()")
    void clearInvalidatesSession() {
        Web web = Web.get("/x").loginAs(Web.manager());

        AuthUtil.clear(web.req);

        verify(web.session).invalidate();
    }

    @Test
    @DisplayName("TC_UTIL_03: clear khi không có session -> không ném lỗi và không tạo session")
    void clearWithoutSessionDoesNothing() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getSession(false)).thenReturn(null);

        AuthUtil.clear(req);

        verify(req, never()).getSession(true);
        verify(req, never()).getSession();
    }
}

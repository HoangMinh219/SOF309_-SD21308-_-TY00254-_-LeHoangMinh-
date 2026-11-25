package com.polycoffee.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.support.Web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;

/** TC_FILTER_02: nhân viên truy cập vùng /manager bị trả HTTP 403, chain không được gọi. */
class TC_FILTER_02_StaffForbiddenOnManagerAreaTest {

    @ParameterizedTest(name = "[{index}] servletPath={0}")
    @CsvSource({
        "/manager/bills",
        "/manager/categories",
        "/manager/stats/revenue"
    })
    @DisplayName("TC_FILTER_02: nhân viên vào vùng quản lý -> sendError(403), không gọi chain")
    void staffGetsForbiddenOnManagerArea(String servletPath) throws Exception {
        Web web = Web.get(servletPath).loginAs(Web.staff());
        FilterChain chain = mock(FilterChain.class);

        new AuthFilter().doFilter(web.req, web.resp, chain);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, web.errorStatus());
        verify(web.resp).sendError(403, "Chỉ quản lý mới được truy cập chức năng này");
        verify(chain, never()).doFilter(any(ServletRequest.class), any(ServletResponse.class));
        assertNull(web.redirectedTo());
    }
}

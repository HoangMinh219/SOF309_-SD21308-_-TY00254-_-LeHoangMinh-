package com.polycoffee.filter;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.support.Web;

import jakarta.servlet.FilterChain;

/** TC_FILTER_03: quản lý được đi tiếp ở mọi vùng; nhân viên được đi tiếp ở /staff và /change-password. */
class TC_FILTER_03_ManagerAllowedTest {

    @ParameterizedTest(name = "[{index}] quản lý, servletPath={0}")
    @CsvSource({
        "/manager/bills",
        "/staff/bills",
        "/change-password"
    })
    @DisplayName("TC_FILTER_03: quản lý -> chain.doFilter đúng 1 lần, không redirect, không sendError")
    void managerPassesThrough(String servletPath) throws Exception {
        Web web = Web.get(servletPath).loginAs(Web.manager());
        FilterChain chain = mock(FilterChain.class);

        new AuthFilter().doFilter(web.req, web.resp, chain);

        verify(chain).doFilter(web.req, web.resp);
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
        verify(web.resp, never()).sendRedirect(anyString());
        verify(web.resp, never()).sendError(anyInt());
        verify(web.resp, never()).sendError(anyInt(), anyString());
        verifyNoInteractions(web.resp);
    }

    @ParameterizedTest(name = "[{index}] nhân viên, servletPath={0}")
    @CsvSource({
        "/staff/bills",
        "/change-password"
    })
    @DisplayName("TC_FILTER_03: nhân viên vào /staff/* và /change-password -> được đi tiếp")
    void staffPassesThroughOnStaffArea(String servletPath) throws Exception {
        Web web = Web.get(servletPath).loginAs(Web.staff());
        FilterChain chain = mock(FilterChain.class);

        new AuthFilter().doFilter(web.req, web.resp, chain);

        verify(chain).doFilter(web.req, web.resp);
        assertNull(web.redirectedTo());
        assertNull(web.errorStatus());
        verifyNoInteractions(web.resp);
    }
}

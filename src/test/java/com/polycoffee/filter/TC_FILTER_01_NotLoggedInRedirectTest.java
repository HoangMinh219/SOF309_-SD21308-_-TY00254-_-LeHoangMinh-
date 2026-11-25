package com.polycoffee.filter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.support.Web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

/** TC_FILTER_01: chưa đăng nhập vào vùng /manager, /staff, /change-password thì bị chuyển về /login. */
class TC_FILTER_01_NotLoggedInRedirectTest {

    @ParameterizedTest(name = "[{index}] servletPath={0}")
    @CsvSource({
        "/manager/bills",
        "/manager/drinks",
        "/staff/bills",
        "/change-password"
    })
    @DisplayName("TC_FILTER_01: chưa có session user -> redirect /polycoffee/login, không gọi chain")
    void notLoggedInIsRedirectedToLogin(String servletPath) throws Exception {
        Web web = Web.get(servletPath);
        FilterChain chain = mock(FilterChain.class);

        new AuthFilter().doFilter(web.req, web.resp, chain);

        assertEquals("/polycoffee/login", web.redirectedTo());
        verify(web.resp).sendRedirect("/polycoffee/login");
        verify(chain, never()).doFilter(any(ServletRequest.class), any(ServletResponse.class));
        verify(web.resp, never()).sendError(anyInt());
        verify(web.resp, never()).sendError(anyInt(), anyString());
        assertNull(web.errorStatus());
    }
}

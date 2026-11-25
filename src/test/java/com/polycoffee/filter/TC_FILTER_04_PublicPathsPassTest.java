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

/** TC_FILTER_04: các đường dẫn công khai đi tiếp mà không cần đăng nhập. */
class TC_FILTER_04_PublicPathsPassTest {

    @ParameterizedTest(name = "[{index}] servletPath={0}")
    @CsvSource({
        "/login",
        "/logout",
        "/home",
        "/",
        "/css/style.css",
        "/images/cafe-den.jpg"
    })
    @DisplayName("TC_FILTER_04: khách chưa đăng nhập vào trang công khai -> chain.doFilter, không redirect")
    void publicPathsPassWithoutLogin(String servletPath) throws Exception {
        Web web = Web.get(servletPath);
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
}

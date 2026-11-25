package com.polycoffee.filter;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

/** TC_FILTER_05: Utf8Filter đặt UTF-8 cho request và response trước khi gọi chain.doFilter. */
class TC_FILTER_05_Utf8EncodingAppliedTest {

    @Test
    @DisplayName("TC_FILTER_05: setCharacterEncoding(UTF-8) cho request và response được gọi trước chain.doFilter")
    void appliesUtf8BeforeChain() throws Exception {
        ServletRequest req = mock(ServletRequest.class);
        ServletResponse resp = mock(ServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        new Utf8Filter().doFilter(req, resp, chain);

        InOrder order = inOrder(req, resp, chain);
        order.verify(req).setCharacterEncoding("UTF-8");
        order.verify(resp).setCharacterEncoding("UTF-8");
        order.verify(chain).doFilter(req, resp);
        order.verifyNoMoreInteractions();
    }
}

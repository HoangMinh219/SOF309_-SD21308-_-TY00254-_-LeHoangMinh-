package com.polycoffee.support;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;

import org.mockito.ArgumentCaptor;

import com.polycoffee.Entity.User;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Request / response / session giả lập (Mockito) dùng chung cho test Controller và Filter.
 *
 * <pre>
 * Web web = Web.get("/manager/categories", "action", "edit", "id", "5");   // GET
 * Web web = Web.post("/login", "email", "a@b.com", "password", "123456");  // POST
 * web.loginAs(Web.manager());                                              // tùy chọn: đã đăng nhập
 * web.run(controller);                                                     // gọi controller.service(req, resp)
 * web.redirectedTo() / web.forwardedTo() / web.errorStatus() / web.attr("error")
 * </pre>
 */
public class Web {
    public static final String CTX = "/polycoffee";

    public final HttpServletRequest req = mock(HttpServletRequest.class);
    public final HttpServletResponse resp = mock(HttpServletResponse.class);
    public final HttpSession session = mock(HttpSession.class);
    public final RequestDispatcher dispatcher = mock(RequestDispatcher.class);

    private final Map<String, String> params = new HashMap<>();
    private final Map<String, Object> requestAttrs = new HashMap<>();
    private final Map<String, Object> sessionAttrs = new HashMap<>();
    private final ArgumentCaptor<String> forwardPath = ArgumentCaptor.forClass(String.class);
    private boolean hasSession;

    private Web(String method, String servletPath, String... paramKeyValues) {
        for (int i = 0; i + 1 < paramKeyValues.length; i += 2) {
            if (paramKeyValues[i + 1] != null) {
                params.put(paramKeyValues[i], paramKeyValues[i + 1]);
            }
        }
        when(req.getMethod()).thenReturn(method);
        when(req.getServletPath()).thenReturn(servletPath);
        when(req.getContextPath()).thenReturn(CTX);
        when(req.getParameter(anyString())).thenAnswer(inv -> params.get(inv.<String>getArgument(0)));
        doAnswer(inv -> requestAttrs.put(inv.getArgument(0), inv.getArgument(1)))
                .when(req).setAttribute(anyString(), org.mockito.ArgumentMatchers.any());
        when(req.getAttribute(anyString())).thenAnswer(inv -> requestAttrs.get(inv.<String>getArgument(0)));
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        // getSession(false) chỉ trả session khi đã đăng nhập; getSession(true) luôn tạo được session
        when(req.getSession(anyBoolean())).thenAnswer(inv -> {
            boolean create = inv.getArgument(0);
            if (create) {
                hasSession = true;
            }
            return hasSession ? session : null;
        });
        when(req.getSession()).thenAnswer(inv -> {
            hasSession = true;
            return session;
        });
        when(session.getAttribute(anyString())).thenAnswer(inv -> sessionAttrs.get(inv.<String>getArgument(0)));
        doAnswer(inv -> sessionAttrs.put(inv.getArgument(0), inv.getArgument(1)))
                .when(session).setAttribute(anyString(), org.mockito.ArgumentMatchers.any());
    }

    public static Web get(String servletPath, String... paramKeyValues) {
        return new Web("GET", servletPath, paramKeyValues);
    }

    public static Web post(String servletPath, String... paramKeyValues) {
        return new Web("POST", servletPath, paramKeyValues);
    }

    /** Đặt trạng thái đã đăng nhập: session tồn tại và chứa user. */
    public Web loginAs(User user) {
        hasSession = true;
        sessionAttrs.put("user", user);
        return this;
    }

    /** Gọi servlet.service(req, resp) (public, tự chọn doGet hoặc doPost theo method). */
    public Web run(HttpServlet servlet) throws Exception {
        servlet.service(req, resp);
        return this;
    }

    // ---------- đọc kết quả ----------

    /** Đường dẫn trong lệnh forward, hoặc null nếu không forward. */
    public String forwardedTo() {
        try {
            verify(req).getRequestDispatcher(forwardPath.capture());
            verify(dispatcher).forward(req, resp);
            return forwardPath.getValue();
        } catch (Throwable notForwarded) {
            return null;
        } 
    }

    /** URL trong lệnh sendRedirect, hoặc null nếu không redirect. */
    public String redirectedTo() {
        ArgumentCaptor<String> url = ArgumentCaptor.forClass(String.class);
        try {
            verify(resp).sendRedirect(url.capture());
            return url.getValue();
        } catch (Throwable notRedirected) {
            return null;
        }
    }

    /** Mã trạng thái trong lệnh sendError, hoặc null nếu không có. */
    public Integer errorStatus() {
        ArgumentCaptor<Integer> code = ArgumentCaptor.forClass(Integer.class);
        try {
            verify(resp).sendError(code.capture(), anyString());
            return code.getValue();
        } catch (Throwable noError) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    public <T> T attr(String name) {
        return (T) requestAttrs.get(name);
    }

    @SuppressWarnings("unchecked")
    public <T> T sessionAttr(String name) {
        return (T) sessionAttrs.get(name);
    }

    // ---------- dữ liệu mẫu ----------

    public static User manager() {
        return new User(1, "Nguyễn Quản Lý", "manager@polycoffee.com", "hash", true, true);
    }

    public static User staff() {
        return new User(2, "Trần Văn Nhân", "staff1@polycoffee.com", "hash", false, true);
    }

    public static User staff(int id) {
        return new User(id, "Nhân viên " + id, "staff" + id + "@polycoffee.com", "hash", false, true);
    }
}

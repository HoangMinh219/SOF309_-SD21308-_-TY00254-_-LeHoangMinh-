package com.polycoffee.filter;

import java.io.IOException;

import com.polycoffee.Util.AuthUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Lab 4 - Bài 2 (Y2 phân quyền):
 * - /staff/* và /change-password: phải đăng nhập, chưa đăng nhập thì chuyển về /login.
 * - /manager/*: chỉ quản lý, nhân viên bị trả HTTP 403.
 * Trang chủ, /login, /logout, css, images không cần đăng nhập.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getServletPath();

        boolean managerArea = path.equals("/manager") || path.startsWith("/manager/");
        boolean staffArea = path.equals("/staff") || path.startsWith("/staff/") || path.equals("/change-password");

        if (!managerArea && !staffArea) {
            chain.doFilter(request, response);
            return;
        }
        if (!AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (managerArea && !AuthUtil.isManager(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ quản lý mới được truy cập chức năng này");
            return;
        }
        chain.doFilter(request, response);
    }
}

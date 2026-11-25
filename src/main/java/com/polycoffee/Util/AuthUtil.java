package com.polycoffee.Util;

import com.polycoffee.Entity.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Lab 4 - Bài 1: lưu và đọc người dùng đăng nhập trong session. */
public final class AuthUtil {
    public static final String USER_KEY = "user";

    private AuthUtil() {}

    public static void setUser(HttpServletRequest request, User user) {
        if (request.getSession(false) != null) {
            request.changeSessionId(); // chống session fixation
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(USER_KEY, user);
    }

    public static User getUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (User) session.getAttribute(USER_KEY);
    }

    public static boolean isAuthenticated(HttpServletRequest request) {
        return getUser(request) != null;
    }

    public static boolean isManager(HttpServletRequest request) {
        User user = getUser(request);
        return user != null && user.isManager();
    }

    /** Đăng xuất: hủy toàn bộ session. */
    public static void clear(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}

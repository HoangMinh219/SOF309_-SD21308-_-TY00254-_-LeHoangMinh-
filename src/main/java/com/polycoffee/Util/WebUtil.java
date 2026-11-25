package com.polycoffee.Util;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Forward, redirect và thông báo flash (hiện một lần sau khi redirect) dùng chung cho Controller. */
public final class WebUtil {
    public static final String FLASH = "flash";
    public static final String FLASH_ERROR = "flashError";

    private WebUtil() {}

    public static void forward(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            moveFlash(session, req, FLASH);
            moveFlash(session, req, FLASH_ERROR);
        }
        req.getRequestDispatcher(view).forward(req, resp);
    }

    private static void moveFlash(HttpSession session, HttpServletRequest req, String key) {
        Object value = session.getAttribute(key);
        if (value != null) {
            req.setAttribute(key, value);
            session.removeAttribute(key);
        }
    }

    public static void redirect(HttpServletRequest req, HttpServletResponse resp, String path) throws IOException {
        resp.sendRedirect(req.getContextPath() + path);
    }

    public static void flash(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH, message);
    }

    public static void flashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute(FLASH_ERROR, message);
    }
}

package com.polycoffee.controller.auth;

import java.io.IOException;

import com.polycoffee.Entity.User;
import com.polycoffee.Util.AuthUtil;
import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Y1: đăng nhập, đăng xuất, đổi mật khẩu (Lab 4 - Bài 3). */
@WebServlet(urlPatterns = {"/login", "/logout", "/change-password"})
public class AuthController extends HttpServlet {
    static final String LOGIN_VIEW = "/WEB-INF/views/auth/login.jsp";
    static final String CHANGE_PASSWORD_VIEW = "/WEB-INF/views/auth/change-password.jsp";
    public static final String MANAGER_HOME = "/manager/bills";
    public static final String STAFF_HOME = "/staff/bills";

    private final AuthService authService;

    public AuthController() {
        this(new AuthService());
    }

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout":
                AuthUtil.clear(req);
                WebUtil.redirect(req, resp, "/login");
                break;
            case "/change-password":
                WebUtil.forward(req, resp, CHANGE_PASSWORD_VIEW);
                break;
            default:
                if (AuthUtil.isAuthenticated(req)) {
                    WebUtil.redirect(req, resp, homeFor(AuthUtil.getUser(req)));
                } else {
                    WebUtil.forward(req, resp, LOGIN_VIEW);
                }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/change-password".equals(req.getServletPath())) {
            changePassword(req, resp);
        } else {
            login(req, resp);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = ParamUtil.getString(req, "email", "");
        String password = req.getParameter("password");
        try {
            User user = authService.login(email, password);
            AuthUtil.setUser(req, user);
            WebUtil.redirect(req, resp, homeFor(user));
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("email", email);
            WebUtil.forward(req, resp, LOGIN_VIEW);
        }
    }

    private void changePassword(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = AuthUtil.getUser(req);
        try {
            authService.changePassword(user.getId(),
                    req.getParameter("oldPassword"), req.getParameter("newPassword"), req.getParameter("confirm"));
            WebUtil.flash(req, "Đổi mật khẩu thành công");
            WebUtil.redirect(req, resp, homeFor(user));
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            WebUtil.forward(req, resp, CHANGE_PASSWORD_VIEW);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    static String homeFor(User user) {
        return user.isManager() ? MANAGER_HOME : STAFF_HOME;
    }
}

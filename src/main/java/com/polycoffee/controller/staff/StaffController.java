package com.polycoffee.controller.staff;

import java.io.IOException;

import com.polycoffee.Entity.User;
import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.UserService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Quản lý nhân viên: tìm kiếm (tên, email, trạng thái) + phân trang, CRUD, cấp lại mật khẩu (Lab 5 - Bài 2, 3). */
@WebServlet("/manager/staff")
public class StaffController extends HttpServlet {
    static final String LIST_VIEW = "/WEB-INF/views/manager/staff/list.jsp";
    static final String FORM_VIEW = "/WEB-INF/views/manager/staff/form.jsp";
    static final String LIST_URL = "/manager/staff";

    private final UserService userService;

    public StaffController() {
        this(new UserService());
    }

    public StaffController(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "list");
        try {
            if ("new".equals(action)) {
                User u = new User();
                u.setEnabled(true);
                req.setAttribute("staff", u);
                WebUtil.forward(req, resp, FORM_VIEW);
            } else if ("edit".equals(action)) {
                req.setAttribute("staff", userService.findById(ParamUtil.getInt(req, "id", 0)));
                WebUtil.forward(req, resp, FORM_VIEW);
            } else {
                String name = ParamUtil.getString(req, "name", "");
                String email = ParamUtil.getString(req, "email", "");
                Boolean enabled = ParamUtil.getBooleanOrNull(req, "enabled");
                req.setAttribute("page", userService.search(name, email, enabled, ParamUtil.getInt(req, "page", 1)));
                req.setAttribute("name", name);
                req.setAttribute("email", email);
                req.setAttribute("enabled", enabled);
                req.setAttribute("query", ParamUtil.buildQuery("name", name, "email", email,
                        "enabled", enabled == null ? "" : String.valueOf(enabled)));
                WebUtil.forward(req, resp, LIST_VIEW);
            }
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "");
        int id = ParamUtil.getInt(req, "id", 0);
        try {
            if ("save".equals(action)) {
                User u = new User(id > 0 ? id : null, ParamUtil.getString(req, "fullname", ""),
                        ParamUtil.getString(req, "email", ""), null, false, ParamUtil.getBoolean(req, "enabled", false));
                try {
                    if (id > 0) {
                        userService.update(u);
                        WebUtil.flash(req, "Đã cập nhật nhân viên");
                    } else {
                        userService.create(u, req.getParameter("password"));
                        WebUtil.flash(req, "Đã thêm nhân viên");
                    }
                } catch (ValidationException e) {
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("staff", u);
                    WebUtil.forward(req, resp, FORM_VIEW);
                    return;
                }
            } else if ("delete".equals(action)) {
                userService.delete(id);
                WebUtil.flash(req, "Đã xóa nhân viên");
            } else if ("reset-password".equals(action)) {
                userService.resetPassword(id);
                WebUtil.flash(req, "Đã gửi mật khẩu mới qua email của nhân viên");
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Hành động không hợp lệ");
                return;
            }
            WebUtil.redirect(req, resp, LIST_URL);
        } catch (ValidationException e) { // lỗi khi xóa / cấp lại mật khẩu
            WebUtil.flashError(req, e.getMessage());
            WebUtil.redirect(req, resp, LIST_URL);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}

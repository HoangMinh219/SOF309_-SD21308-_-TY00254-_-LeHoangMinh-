package com.polycoffee.controller.bill;

import java.io.IOException;

import com.polycoffee.Entity.User;
import com.polycoffee.Util.AuthUtil;
import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.BillService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Quản lý hóa đơn phía quản lý: danh sách phân trang 10 dòng, xem chi tiết, hủy đơn (Lab 6 - Bài 1). */
@WebServlet("/manager/bills")
public class BillManageController extends HttpServlet {
    static final String LIST_VIEW = "/WEB-INF/views/manager/bill/list.jsp";
    static final String DETAIL_VIEW = "/WEB-INF/views/manager/bill/detail.jsp";
    static final String BASE_URL = "/manager/bills";

    private final BillService billService;

    public BillManageController() {
        this(new BillService());
    }

    public BillManageController(BillService billService) {
        this.billService = billService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = AuthUtil.getUser(req);
        try {
            if ("view".equals(ParamUtil.getString(req, "action", "list"))) {
                req.setAttribute("bill", billService.getBill(ParamUtil.getLong(req, "id", 0), user));
                WebUtil.forward(req, resp, DETAIL_VIEW);
            } else {
                req.setAttribute("page", billService.listAll(user, ParamUtil.getInt(req, "page", 1)));
                WebUtil.forward(req, resp, LIST_VIEW);
            }
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        } catch (ForbiddenException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = AuthUtil.getUser(req);
        long id = ParamUtil.getLong(req, "id", 0);
        try {
            if ("cancel".equals(ParamUtil.getString(req, "action", ""))) {
                billService.cancelByManager(id, user);
                WebUtil.flash(req, "Đã hủy hóa đơn #" + id);
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Hành động không hợp lệ");
                return;
            }
        } catch (ValidationException e) {
            WebUtil.flashError(req, e.getMessage());
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
            return;
        } catch (ForbiddenException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        }
        WebUtil.redirect(req, resp, BASE_URL + "?action=view&id=" + id);
    }
}

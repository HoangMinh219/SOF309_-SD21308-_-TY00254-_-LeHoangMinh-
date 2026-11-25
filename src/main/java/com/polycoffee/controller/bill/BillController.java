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
import com.polycoffee.service.DrinkService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Phiếu bán hàng của nhân viên (quản lý cũng dùng được).
 * GET: danh sách phiếu của mình (lịch sử bán hàng) hoặc ?action=view&id= xem và sửa phiếu.
 * POST: create, add, update, remove, pay, cancel.
 */
@WebServlet("/staff/bills")
public class BillController extends HttpServlet {
    static final String LIST_VIEW = "/WEB-INF/views/staff/bill/list.jsp";
    static final String DETAIL_VIEW = "/WEB-INF/views/staff/bill/detail.jsp";
    static final String BASE_URL = "/staff/bills";

    private final BillService billService;
    private final DrinkService drinkService;

    public BillController() {
        this(new BillService(), new DrinkService());
    }

    public BillController(BillService billService, DrinkService drinkService) {
        this.billService = billService;
        this.drinkService = drinkService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = AuthUtil.getUser(req);
        try {
            if ("view".equals(ParamUtil.getString(req, "action", "list"))) {
                req.setAttribute("bill", billService.getBill(ParamUtil.getLong(req, "id", 0), user));
                req.setAttribute("drinks", drinkService.findAvailable());
                WebUtil.forward(req, resp, DETAIL_VIEW);
            } else {
                req.setAttribute("page", billService.history(user, ParamUtil.getInt(req, "page", 1)));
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
        String action = ParamUtil.getString(req, "action", "");
        long id = ParamUtil.getLong(req, "id", 0);
        int drinkId = ParamUtil.getInt(req, "drinkId", 0);
        int quantity = ParamUtil.getInt(req, "quantity", 0);
        try {
            switch (action) {
                case "create":
                    id = billService.createBill(user);
                    WebUtil.flash(req, "Đã tạo phiếu bán hàng #" + id);
                    break;
                case "add":
                    billService.addItem(id, drinkId, quantity, user);
                    break;
                case "update":
                    billService.setQuantity(id, drinkId, quantity, user);
                    break;
                case "remove":
                    billService.removeItem(id, drinkId, user);
                    break;
                case "pay":
                    billService.pay(id, user);
                    WebUtil.flash(req, "Đã thanh toán phiếu #" + id);
                    break;
                case "cancel":
                    billService.cancel(id, user);
                    WebUtil.flash(req, "Đã hủy phiếu #" + id);
                    break;
                default:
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
        WebUtil.redirect(req, resp, id > 0 ? BASE_URL + "?action=view&id=" + id : BASE_URL);
    }
}

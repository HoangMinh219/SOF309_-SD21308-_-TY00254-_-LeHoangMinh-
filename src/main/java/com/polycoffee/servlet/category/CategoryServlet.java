package com.polycoffee.servlet.category;

import java.io.IOException;

import com.polycoffee.Entity.Category;
import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.CategoryService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Quản lý loại đồ uống (Lab 4 - Bài 4). GET: list/new/edit. POST: save/delete. */
@WebServlet("/manager/categories")
public class CategoryServlet extends HttpServlet {
    static final String LIST_VIEW = "/WEB-INF/views/manager/category/list.jsp";
    static final String FORM_VIEW = "/WEB-INF/views/manager/category/form.jsp";
    static final String LIST_URL = "/manager/categories";

    private final CategoryService categoryService;

    public CategoryServlet() {
        this(new CategoryService());
    }

    public CategoryServlet(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "list");
        try {
            if ("new".equals(action)) {
                req.setAttribute("category", new Category());
                showPage(req, resp, FORM_VIEW);
            } else if ("edit".equals(action)) {
                req.setAttribute("category", categoryService.findById(ParamUtil.getInt(req, "id", 0)));
                showPage(req, resp, FORM_VIEW);
            } else {
                showPage(req, resp, LIST_VIEW);
            }
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "");
        int id = ParamUtil.getInt(req, "id", 0);
        String name = ParamUtil.getString(req, "name", "");
        try {
            if ("delete".equals(action)) {
                categoryService.delete(id);
                WebUtil.flash(req, "Đã xóa loại đồ uống");
            } else if ("save".equals(action)) {
                try {
                    if (id > 0) {
                        categoryService.update(id, name);
                        WebUtil.flash(req, "Đã cập nhật loại đồ uống");
                    } else {
                        categoryService.create(name);
                        WebUtil.flash(req, "Đã thêm loại đồ uống");
                    }
                } catch (ValidationException e) {
                    req.setAttribute("error", e.getMessage());
                    req.setAttribute("category", new Category(id > 0 ? id : null, name));
                    showPage(req, resp, FORM_VIEW);
                    return;
                }
            } else {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Hành động không hợp lệ");
                return;
            }
            WebUtil.redirect(req, resp, LIST_URL);
        } catch (ValidationException e) { // lỗi khi xóa
            WebUtil.flashError(req, e.getMessage());
            WebUtil.redirect(req, resp, LIST_URL);
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    private void showPage(HttpServletRequest req, HttpServletResponse resp, String view)
            throws ServletException, IOException {
        req.setAttribute("categories", categoryService.findAll());
        WebUtil.forward(req, resp, view);
    }
}

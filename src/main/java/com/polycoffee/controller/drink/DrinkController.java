package com.polycoffee.controller.drink;

import java.io.IOException;

import com.polycoffee.Entity.Drink;
import com.polycoffee.Util.FileUtil;
import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Quản lý đồ uống: tìm kiếm (tên, loại, trạng thái) + phân trang 10 dòng, và CRUD (Lab 5 - Bài 1). */
@WebServlet("/manager/drinks")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024)
public class DrinkController extends HttpServlet {
    static final String LIST_VIEW = "/WEB-INF/views/manager/drink/list.jsp";
    static final String FORM_VIEW = "/WEB-INF/views/manager/drink/form.jsp";
    static final String LIST_URL = "/manager/drinks";

    private final DrinkService drinkService;
    private final CategoryService categoryService;

    public DrinkController() {
        this(new DrinkService(), new CategoryService());
    }

    public DrinkController(DrinkService drinkService, CategoryService categoryService) {
        this.drinkService = drinkService;
        this.categoryService = categoryService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "list");
        try {
            if ("new".equals(action)) {
                Drink drink = new Drink();
                drink.setAvailable(true);
                showForm(req, resp, drink);
            } else if ("edit".equals(action)) {
                showForm(req, resp, drinkService.findById(ParamUtil.getInt(req, "id", 0)));
            } else {
                String keyword = ParamUtil.getString(req, "keyword", "");
                Integer categoryId = ParamUtil.getIntOrNull(req, "categoryId");
                Boolean available = ParamUtil.getBooleanOrNull(req, "available");
                req.setAttribute("page", drinkService.search(keyword, categoryId, available, ParamUtil.getInt(req, "page", 1)));
                req.setAttribute("categories", categoryService.findAll());
                req.setAttribute("keyword", keyword);
                req.setAttribute("categoryId", categoryId);
                req.setAttribute("available", available);
                req.setAttribute("query", ParamUtil.buildQuery("keyword", keyword,
                        "categoryId", categoryId == null ? "" : String.valueOf(categoryId),
                        "available", available == null ? "" : String.valueOf(available)));
                WebUtil.forward(req, resp, LIST_VIEW);
            }
        } catch (NotFoundException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = ParamUtil.getString(req, "action", "");
        try {
            if ("delete".equals(action)) {
                drinkService.delete(ParamUtil.getInt(req, "id", 0));
                WebUtil.flash(req, "Đã xóa đồ uống");
            } else if ("save".equals(action)) {
                Drink drink = readDrink(req);
                try {
                    String uploaded = FileUtil.saveImage(req, "imageFile");
                    if (uploaded != null) {
                        drink.setImage(uploaded);
                    }
                    if (drink.getId() != null) {
                        drinkService.update(drink);
                        WebUtil.flash(req, "Đã cập nhật đồ uống");
                    } else {
                        drinkService.create(drink);
                        WebUtil.flash(req, "Đã thêm đồ uống");
                    }
                } catch (ValidationException e) {
                    req.setAttribute("error", e.getMessage());
                    showForm(req, resp, drink);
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

    private void showForm(HttpServletRequest req, HttpServletResponse resp, Drink drink) throws ServletException, IOException {
        req.setAttribute("drink", drink);
        req.setAttribute("categories", categoryService.findAll());
        WebUtil.forward(req, resp, FORM_VIEW);
    }

    /** Đọc form. Giảm giá nhập theo phần trăm (0 đến 100) và đổi sang tỉ lệ 0 đến 1. */
    private Drink readDrink(HttpServletRequest req) {
        Drink d = new Drink();
        int id = ParamUtil.getInt(req, "id", 0);
        d.setId(id > 0 ? id : null);
        d.setName(ParamUtil.getString(req, "name", ""));
        d.setUnitPrice(ParamUtil.getLong(req, "unitPrice", 0));
        d.setDiscount(ParamUtil.getDouble(req, "discount", 0) / 100.0);
        d.setAvailable(ParamUtil.getBoolean(req, "available", false));
        d.setCategoryId(ParamUtil.getIntOrNull(req, "categoryId"));
        String current = ParamUtil.getString(req, "currentImage", "");
        d.setImage(current.isEmpty() ? null : current);
        return d;
    }
}

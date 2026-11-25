package com.polycoffee.controller.home;

import java.io.IOException;

import com.polycoffee.Util.WebUtil;
import com.polycoffee.service.CategoryService;
import com.polycoffee.service.DrinkService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Khách hàng xem các đồ uống đang bán gồm hình ảnh và giá (không cần đăng nhập). */
@WebServlet(urlPatterns = {"/home", ""})
public class HomeController extends HttpServlet {
    static final String VIEW = "/WEB-INF/views/home.jsp";

    private final DrinkService drinkService;
    private final CategoryService categoryService;

    public HomeController() {
        this(new DrinkService(), new CategoryService());
    }

    public HomeController(DrinkService drinkService, CategoryService categoryService) {
        this.drinkService = drinkService;
        this.categoryService = categoryService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("drinks", drinkService.findAvailable());
        req.setAttribute("categories", categoryService.findAll());
        WebUtil.forward(req, resp, VIEW);
    }
}

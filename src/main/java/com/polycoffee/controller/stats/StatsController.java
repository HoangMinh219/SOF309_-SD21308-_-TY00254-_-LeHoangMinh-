package com.polycoffee.controller.stats;

import java.io.IOException;
import java.time.LocalDate;

import com.polycoffee.Util.ParamUtil;
import com.polycoffee.Util.WebUtil;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.StatsService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Thống kê theo khoảng thời gian: top 5 đồ uống bán chạy và doanh thu dạng biểu đồ (Lab 6 - Bài 2, 3). */
@WebServlet(urlPatterns = {"/manager/stats/top-drinks", "/manager/stats/revenue"})
public class StatsController extends HttpServlet {
    static final String TOP_VIEW = "/WEB-INF/views/manager/stats/top-drinks.jsp";
    static final String REVENUE_VIEW = "/WEB-INF/views/manager/stats/revenue.jsp";
    static final int DEFAULT_DAYS = 30;

    private final StatsService statsService;

    public StatsController() {
        this(new StatsService());
    }

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        boolean revenue = req.getServletPath().endsWith("/revenue");
        String view = revenue ? REVENUE_VIEW : TOP_VIEW;
        LocalDate today = LocalDate.now();
        try {
            LocalDate to = ParamUtil.getDate(req, "to", today);
            LocalDate from = ParamUtil.getDate(req, "from", to.minusDays(DEFAULT_DAYS - 1L));
            req.setAttribute("from", from);
            req.setAttribute("to", to);
            if (revenue) {
                req.setAttribute("report", statsService.revenue(from, to));
            } else {
                req.setAttribute("topDrinks", statsService.topDrinks(from, to));
            }
        } catch (ValidationException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("from", ParamUtil.getString(req, "from", ""));
            req.setAttribute("to", ParamUtil.getString(req, "to", ""));
        }
        WebUtil.forward(req, resp, view);
    }
}

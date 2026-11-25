package com.polycoffee.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.polycoffee.DAO.StatsDAO;
import com.polycoffee.dto.RevenuePoint;
import com.polycoffee.dto.RevenueReport;
import com.polycoffee.dto.TopDrink;
import com.polycoffee.exception.ValidationException;

/** Thống kê 5 đồ uống bán chạy và doanh thu theo khoảng thời gian (Lab 6 - Bài 2, 3). */
public class StatsService {
    public static final int TOP_LIMIT = 5;

    private final StatsDAO statsDAO;

    public StatsService() {
        this(new StatsDAO());
    }

    public StatsService(StatsDAO statsDAO) {
        this.statsDAO = statsDAO;
    }

    public List<TopDrink> topDrinks(LocalDate from, LocalDate to) {
        checkRange(from, to);
        return statsDAO.topDrinks(from, to, TOP_LIMIT);
    }

    public RevenueReport revenue(LocalDate from, LocalDate to) {
        checkRange(from, to);
        Map<LocalDate, RevenuePoint> byDay = new HashMap<>();
        for (RevenuePoint p : statsDAO.revenueByDay(from, to)) {
            byDay.put(p.getDate(), p);
        }
        List<RevenuePoint> points = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            points.add(byDay.getOrDefault(d, new RevenuePoint(d, 0, 0)));
        }
        return new RevenueReport(points);
    }

    private void checkRange(LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new ValidationException("Vui lòng chọn khoảng thời gian");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc");
        }
    }
}

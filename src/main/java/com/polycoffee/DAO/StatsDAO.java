package com.polycoffee.DAO;

import java.time.LocalDate;
import java.util.List;

import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.dto.RevenuePoint;
import com.polycoffee.dto.TopDrink;

/** Lab 6: thống kê, chỉ tính hóa đơn đã thanh toán (status = 1) theo ngày thanh toán. */
public class StatsDAO {

    public List<TopDrink> topDrinks(LocalDate from, LocalDate to, int limit) {
        return JdbcUtil.executeQuery(
                "SELECT k.id, k.name, SUM(d.quantity) AS qty, "
              + "ROUND(SUM(d.unit_price * (1 - d.discount) * d.quantity)) AS revenue "
              + "FROM bill_details d JOIN bills b ON b.id = d.bill_id JOIN drinks k ON k.id = d.drink_id "
              + "WHERE b.status = 1 AND DATE(b.checkout_at) BETWEEN ? AND ? "
              + "GROUP BY k.id, k.name ORDER BY qty DESC, revenue DESC LIMIT ?",
                rs -> new TopDrink(rs.getInt("id"), rs.getString("name"), rs.getLong("qty"), rs.getLong("revenue")),
                java.sql.Date.valueOf(from), java.sql.Date.valueOf(to), limit);
    }

    public List<RevenuePoint> revenueByDay(LocalDate from, LocalDate to) {
        return JdbcUtil.executeQuery(
                "SELECT DATE(b.checkout_at) AS day, COUNT(DISTINCT b.id) AS bills, "
              + "ROUND(SUM(d.unit_price * (1 - d.discount) * d.quantity)) AS revenue "
              + "FROM bills b JOIN bill_details d ON d.bill_id = b.id "
              + "WHERE b.status = 1 AND DATE(b.checkout_at) BETWEEN ? AND ? "
              + "GROUP BY DATE(b.checkout_at) ORDER BY day",
                rs -> new RevenuePoint(rs.getDate("day").toLocalDate(), rs.getInt("bills"), rs.getLong("revenue")),
                java.sql.Date.valueOf(from), java.sql.Date.valueOf(to));
    }
}

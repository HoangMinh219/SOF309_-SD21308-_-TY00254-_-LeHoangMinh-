package com.polycoffee.DAO;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import com.polycoffee.Entity.Bill;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;
import com.polycoffee.dto.BillSummary;

public class BillDAO implements CrudDAO<Bill, Long> {
    private static final RowMapper<Bill> MAPPER = rs -> new Bill(
            rs.getLong("id"), rs.getInt("user_id"),
            toLocal(rs.getTimestamp("created_at")), toLocal(rs.getTimestamp("checkout_at")),
            rs.getInt("status"));

    /** Hóa đơn kèm tên nhân viên và tổng tiền (tính trong SQL). */
    private static final String SUMMARY_SQL =
            "SELECT b.id, b.user_id, u.fullname AS staff_name, b.created_at, b.checkout_at, b.status, "
          + "COALESCE(ROUND(SUM(d.unit_price * (1 - d.discount) * d.quantity)), 0) AS total "
          + "FROM bills b JOIN users u ON u.id = b.user_id "
          + "LEFT JOIN bill_details d ON d.bill_id = b.id ";

    private static final RowMapper<BillSummary> SUMMARY_MAPPER = rs -> new BillSummary(
            rs.getLong("id"), rs.getInt("user_id"), rs.getString("staff_name"),
            toLocal(rs.getTimestamp("created_at")), toLocal(rs.getTimestamp("checkout_at")),
            rs.getInt("status"), rs.getLong("total"));

    private static LocalDateTime toLocal(Timestamp ts) {
        return ts == null ? null : ts.toLocalDateTime();
    }

    @Override
    public List<Bill> findAll() {
        return findBySql("SELECT id, user_id, created_at, checkout_at, status FROM bills ORDER BY id");
    }

    @Override
    public int update(Bill bill) {
        return updateStatus(bill.getId(), bill.getStatus(), bill.getCheckoutAt());
    }

    @Override
    public Bill findById(Long id) {
        return JdbcUtil.queryOne("SELECT id, user_id, created_at, checkout_at, status FROM bills WHERE id = ?", MAPPER, id);
    }

    public BillSummary findSummaryById(long id) {
        return JdbcUtil.queryOne(SUMMARY_SQL + "WHERE b.id = ? GROUP BY b.id, u.fullname", SUMMARY_MAPPER, id);
    }

    /** Tạo hóa đơn mới ở trạng thái đang xử lý và trả về id. */
    @Override
    public Long insert(Bill bill) {
        return JdbcUtil.executeInsert("INSERT INTO bills(user_id, status) VALUES (?, ?)", bill.getUserId(), bill.getStatus());
    }

    /** Cập nhật trạng thái; checkoutAt chỉ ghi khi chuyển sang đã thanh toán. */
    public int updateStatus(long id, int status, LocalDateTime checkoutAt) {
        return JdbcUtil.executeUpdate("UPDATE bills SET status = ?, checkout_at = ? WHERE id = ?",
                status, checkoutAt == null ? null : Timestamp.valueOf(checkoutAt), id);
    }

    @Override
    public int delete(Long id) {
        return JdbcUtil.executeUpdate("DELETE FROM bills WHERE id = ?", id);
    }

    /** Lab 6 - Bài 1: toàn bộ hóa đơn, mới nhất trước. */
    public List<BillSummary> findAll(int offset, int limit) {
        return JdbcUtil.executeQuery(SUMMARY_SQL + "GROUP BY b.id, u.fullname ORDER BY b.created_at DESC, b.id DESC LIMIT ? OFFSET ?",
                SUMMARY_MAPPER, limit, offset);
    }

    public long countAll() {
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM bills", rs -> rs.getLong(1));
    }

    /** Lịch sử bán hàng của một nhân viên. */
    public List<BillSummary> findByUser(int userId, int offset, int limit) {
        return JdbcUtil.executeQuery(SUMMARY_SQL + "WHERE b.user_id = ? GROUP BY b.id, u.fullname ORDER BY b.created_at DESC, b.id DESC LIMIT ? OFFSET ?",
                SUMMARY_MAPPER, userId, limit, offset);
    }

    public long countByUser(int userId) {
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM bills WHERE user_id = ?", rs -> rs.getLong(1), userId);
    }

    @Override
    public List<Bill> findBySql(String sql, Object... parameters) {
        return JdbcUtil.executeQuery(sql, MAPPER, parameters);
    }
}

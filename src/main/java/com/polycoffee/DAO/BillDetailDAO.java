package com.polycoffee.DAO;

import java.util.List;

import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;
import com.polycoffee.dto.BillLine;

public class BillDetailDAO {
    private static final RowMapper<BillDetail> MAPPER = rs -> new BillDetail(
            rs.getLong("id"), rs.getLong("bill_id"), rs.getInt("drink_id"),
            rs.getLong("unit_price"), rs.getDouble("discount"), rs.getInt("quantity"));

    private static final RowMapper<BillLine> LINE_MAPPER = rs -> new BillLine(
            rs.getInt("drink_id"), rs.getString("name"),
            rs.getLong("unit_price"), rs.getDouble("discount"), rs.getInt("quantity"));

    public List<BillLine> findLinesByBill(long billId) {
        return JdbcUtil.executeQuery(
                "SELECT d.drink_id, k.name, d.unit_price, d.discount, d.quantity FROM bill_details d "
              + "JOIN drinks k ON k.id = d.drink_id WHERE d.bill_id = ? ORDER BY d.id", LINE_MAPPER, billId);
    }

    public BillDetail findByBillAndDrink(long billId, int drinkId) {
        return JdbcUtil.queryOne(
                "SELECT id, bill_id, drink_id, unit_price, discount, quantity FROM bill_details WHERE bill_id = ? AND drink_id = ?",
                MAPPER, billId, drinkId);
    }

    public long insert(BillDetail d) {
        return JdbcUtil.executeInsert(
                "INSERT INTO bill_details(bill_id, drink_id, unit_price, discount, quantity) VALUES (?,?,?,?,?)",
                d.getBillId(), d.getDrinkId(), d.getUnitPrice(), d.getDiscount(), d.getQuantity());
    }

    public int updateQuantity(long billId, int drinkId, int quantity) {
        return JdbcUtil.executeUpdate("UPDATE bill_details SET quantity = ? WHERE bill_id = ? AND drink_id = ?",
                quantity, billId, drinkId);
    }

    public int delete(long billId, int drinkId) {
        return JdbcUtil.executeUpdate("DELETE FROM bill_details WHERE bill_id = ? AND drink_id = ?", billId, drinkId);
    }

    /** Số dòng hóa đơn có đồ uống này: lớn hơn 0 nghĩa là đã từng bán, không được xóa. */
    public long countByDrink(int drinkId) {
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM bill_details WHERE drink_id = ?", rs -> rs.getLong(1), drinkId);
    }
}

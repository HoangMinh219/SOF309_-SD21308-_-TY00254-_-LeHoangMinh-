package com.polycoffee.DAO;

import java.util.ArrayList;
import java.util.List;

import com.polycoffee.Entity.Drink;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;

public class DrinkDAO implements CrudDAO<Drink, Integer> {
    private static final String COLUMNS = "id, name, image, unit_price, discount, available, category_id";

    private static final RowMapper<Drink> MAPPER = rs -> new Drink(
            rs.getInt("id"), rs.getString("name"), rs.getString("image"),
            rs.getLong("unit_price"), rs.getDouble("discount"),
            rs.getBoolean("available"), rs.getInt("category_id"));

    @Override
    public List<Drink> findAll() {
        return findBySql("SELECT " + COLUMNS + " FROM drinks ORDER BY id");
    }

    /** Đồ uống đang bán, dùng cho trang chủ và màn hình tạo hóa đơn. */
    public List<Drink> findAvailable() {
        return JdbcUtil.executeQuery(
                "SELECT " + COLUMNS + " FROM drinks WHERE available = 1 ORDER BY category_id, name", MAPPER);
    }

    @Override
    public Drink findById(Integer id) {
        return JdbcUtil.queryOne("SELECT " + COLUMNS + " FROM drinks WHERE id = ?", MAPPER, id);
    }

    /** Lab 5 - Bài 1: tìm theo tên, loại, trạng thái (tham số null thì bỏ qua) kèm phân trang. */
    public List<Drink> search(String keyword, Integer categoryId, Boolean available, int offset, int limit) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(keyword, categoryId, available, args);
        args.add(limit);
        args.add(offset);
        return JdbcUtil.executeQuery(
                "SELECT " + COLUMNS + " FROM drinks" + where + " ORDER BY id LIMIT ? OFFSET ?", MAPPER, args.toArray());
    }

    public long count(String keyword, Integer categoryId, Boolean available) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(keyword, categoryId, available, args);
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM drinks" + where, rs -> rs.getLong(1), args.toArray());
    }

    private String buildWhere(String keyword, Integer categoryId, Boolean available, List<Object> args) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        if (keyword != null && !keyword.isBlank()) {
            where.append(" AND name LIKE ?");
            args.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            where.append(" AND category_id = ?");
            args.add(categoryId);
        }
        if (available != null) {
            where.append(" AND available = ?");
            args.add(available);
        }
        return where.toString();
    }

    @Override
    public Integer insert(Drink d) {
        return (int) JdbcUtil.executeInsert(
                "INSERT INTO drinks(name, image, unit_price, discount, available, category_id) VALUES (?,?,?,?,?,?)",
                d.getName(), d.getImage(), d.getUnitPrice(), d.getDiscount(), d.isAvailable(), d.getCategoryId());
    }

    @Override
    public int update(Drink d) {
        return JdbcUtil.executeUpdate(
                "UPDATE drinks SET name=?, image=?, unit_price=?, discount=?, available=?, category_id=? WHERE id=?",
                d.getName(), d.getImage(), d.getUnitPrice(), d.getDiscount(), d.isAvailable(), d.getCategoryId(), d.getId());
    }

    @Override
    public int delete(Integer id) {
        return JdbcUtil.executeUpdate("DELETE FROM drinks WHERE id = ?", id);
    }

    public long countByCategory(int categoryId) {
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM drinks WHERE category_id = ?", rs -> rs.getLong(1), categoryId);
    }

    @Override
    public List<Drink> findBySql(String sql, Object... parameters) {
        return JdbcUtil.executeQuery(sql, MAPPER, parameters);
    }
}

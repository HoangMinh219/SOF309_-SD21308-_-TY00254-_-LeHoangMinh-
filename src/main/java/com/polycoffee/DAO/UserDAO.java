package com.polycoffee.DAO;

import java.util.ArrayList;
import java.util.List;

import com.polycoffee.Entity.User;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;

public class UserDAO implements CrudDAO<User, Integer> {
    private static final String COLUMNS = "id, fullname, email, password, manager, enabled";

    private static final RowMapper<User> MAPPER = rs -> new User(
            rs.getInt("id"), rs.getString("fullname"), rs.getString("email"),
            rs.getString("password"), rs.getBoolean("manager"), rs.getBoolean("enabled"));

    @Override
    public List<User> findAll() {
        return findBySql("SELECT " + COLUMNS + " FROM users ORDER BY id");
    }

    @Override
    public User findById(Integer id) {
        return JdbcUtil.queryOne("SELECT " + COLUMNS + " FROM users WHERE id = ?", MAPPER, id);
    }

    /** Lab 4 - Bài 3: lấy user theo email để đăng nhập. */
    public User findByEmail(String email) {
        return JdbcUtil.queryOne("SELECT " + COLUMNS + " FROM users WHERE LOWER(email) = LOWER(?)", MAPPER, email);
    }

    /** Lab 5 - Bài 2: tìm nhân viên theo tên, email, trạng thái kèm phân trang. */
    public List<User> search(String name, String email, Boolean enabled, int offset, int limit) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(name, email, enabled, args);
        args.add(limit);
        args.add(offset);
        return JdbcUtil.executeQuery(
                "SELECT " + COLUMNS + " FROM users" + where + " ORDER BY id LIMIT ? OFFSET ?", MAPPER, args.toArray());
    }

    public long count(String name, String email, Boolean enabled) {
        List<Object> args = new ArrayList<>();
        String where = buildWhere(name, email, enabled, args);
        return JdbcUtil.queryOne("SELECT COUNT(*) FROM users" + where, rs -> rs.getLong(1), args.toArray());
    }

    private String buildWhere(String name, String email, Boolean enabled, List<Object> args) {
        StringBuilder where = new StringBuilder(" WHERE manager = 0");
        if (name != null && !name.isBlank()) {
            where.append(" AND fullname LIKE ?");
            args.add("%" + name.trim() + "%");
        }
        if (email != null && !email.isBlank()) {
            where.append(" AND email LIKE ?");
            args.add("%" + email.trim() + "%");
        }
        if (enabled != null) {
            where.append(" AND enabled = ?");
            args.add(enabled);
        }
        return where.toString();
    }

    @Override
    public Integer insert(User u) {
        return (int) JdbcUtil.executeInsert(
                "INSERT INTO users(fullname, email, password, manager, enabled) VALUES (?,?,?,?,?)",
                u.getFullname(), u.getEmail(), u.getPassword(), u.isManager(), u.isEnabled());
    }

    /** Không đổi mật khẩu; dùng updatePassword để đổi. */
    @Override
    public int update(User u) {
        return JdbcUtil.executeUpdate(
                "UPDATE users SET fullname=?, email=?, manager=?, enabled=? WHERE id=?",
                u.getFullname(), u.getEmail(), u.isManager(), u.isEnabled(), u.getId());
    }

    public int updatePassword(int id, String passwordHash) {
        return JdbcUtil.executeUpdate("UPDATE users SET password = ? WHERE id = ?", passwordHash, id);
    }

    @Override
    public int delete(Integer id) {
        return JdbcUtil.executeUpdate("DELETE FROM users WHERE id = ?", id);
    }

    @Override
    public List<User> findBySql(String sql, Object... parameters) {
        return JdbcUtil.executeQuery(sql, MAPPER, parameters);
    }
}

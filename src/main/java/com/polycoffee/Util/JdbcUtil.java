package com.polycoffee.Util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import com.polycoffee.exception.DataAccessException;

/**
 * Lab 3 - Bài 3: getConnection, executeQuery, executeUpdate.
 * Cấu hình đọc từ db.properties (classpath); biến môi trường DB_URL, DB_USERNAME, DB_PASSWORD ghi đè nếu có.
 */
public class JdbcUtil {
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = JdbcUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                CONFIG.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không đọc được db.properties", e);
        }
        try {
            Class.forName(setting("db.driver", "DB_DRIVER", "com.mysql.cj.jdbc.Driver"));
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Thiếu MySQL JDBC driver", e);
        }
    }

    private static String setting(String key, String env, String fallback) {
        String fromEnv = System.getenv(env);
        return fromEnv != null && !fromEnv.isBlank() ? fromEnv : CONFIG.getProperty(key, fallback);
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                setting("db.url", "DB_URL", "jdbc:mysql://localhost:3306/polycoffee"),
                setting("db.username", "DB_USERNAME", "root"),
                setting("db.password", "DB_PASSWORD", ""));
    }

    /** SELECT: trả về danh sách đối tượng do mapper tạo ra. */
    public static <T> List<T> executeQuery(String sql, RowMapper<T> mapper, Object... args) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, args);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi truy vấn: " + sql, e);
        }
    }

    /** SELECT chỉ lấy tối đa một dòng; không có thì trả về null. */
    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... args) {
        List<T> list = executeQuery(sql, mapper, args);
        return list.isEmpty() ? null : list.get(0);
    }

    /** INSERT / UPDATE / DELETE: trả về số dòng bị ảnh hưởng. */
    public static int executeUpdate(String sql, Object... args) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, args);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi cập nhật: " + sql, e);
        }
    }

    /** INSERT và trả về khóa tự tăng vừa sinh. */
    public static long executeInsert(String sql, Object... args) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, args);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Lỗi thêm mới: " + sql, e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            ps.setObject(i + 1, args[i]);
        }
    }
}

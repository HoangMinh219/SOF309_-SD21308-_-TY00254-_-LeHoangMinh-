package com.polycoffee.DAO;

import java.util.List;

import com.polycoffee.Entity.Category;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;

public class CategoryDAO {
    private static final RowMapper<Category> MAPPER =
            rs -> new Category(rs.getInt("id"), rs.getString("name"));

    public List<Category> findAll() {
        return JdbcUtil.executeQuery("SELECT id, name FROM categories ORDER BY id", MAPPER);
    }

    public Category findById(int id) {
        return JdbcUtil.queryOne("SELECT id, name FROM categories WHERE id = ?", MAPPER, id);
    }

    public Category findByName(String name) {
        return JdbcUtil.queryOne("SELECT id, name FROM categories WHERE LOWER(name) = LOWER(?)", MAPPER, name);
    }

    /** Trả về id mới sinh. */
    public int insert(Category category) {
        return (int) JdbcUtil.executeInsert("INSERT INTO categories(name) VALUES (?)", category.getName());
    }

    public int update(Category category) {
        return JdbcUtil.executeUpdate("UPDATE categories SET name = ? WHERE id = ?", category.getName(), category.getId());
    }

    public int delete(int id) {
        return JdbcUtil.executeUpdate("DELETE FROM categories WHERE id = ?", id);
    }
}

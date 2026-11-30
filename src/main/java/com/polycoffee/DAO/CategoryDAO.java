package com.polycoffee.DAO;

import java.util.List;

import com.polycoffee.Entity.Category;
import com.polycoffee.Util.JdbcUtil;
import com.polycoffee.Util.RowMapper;

public class CategoryDAO implements CrudDAO<Category, Integer> {
    private static final RowMapper<Category> MAPPER =
            rs -> new Category(rs.getInt("id"), rs.getString("name"));

    @Override
    public List<Category> findAll() {
        return findBySql("SELECT id, name FROM categories ORDER BY id");
    }

    @Override
    public Category findById(Integer id) {
        return JdbcUtil.queryOne("SELECT id, name FROM categories WHERE id = ?", MAPPER, id);
    }

    public Category findByName(String name) {
        return JdbcUtil.queryOne("SELECT id, name FROM categories WHERE LOWER(name) = LOWER(?)", MAPPER, name);
    }

    /** Trả về id mới sinh. */
    @Override
    public Integer insert(Category category) {
        return (int) JdbcUtil.executeInsert("INSERT INTO categories(name) VALUES (?)", category.getName());
    }

    @Override
    public int update(Category category) {
        return JdbcUtil.executeUpdate("UPDATE categories SET name = ? WHERE id = ?", category.getName(), category.getId());
    }

    @Override
    public int delete(Integer id) {
        return JdbcUtil.executeUpdate("DELETE FROM categories WHERE id = ?", id);
    }

    @Override
    public List<Category> findBySql(String sql, Object... parameters) {
        return JdbcUtil.executeQuery(sql, MAPPER, parameters);
    }
}

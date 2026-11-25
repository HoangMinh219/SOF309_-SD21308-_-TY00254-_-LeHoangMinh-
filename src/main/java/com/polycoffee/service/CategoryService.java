package com.polycoffee.service;

import java.util.List;

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Util.ValidationUtil;
import com.polycoffee.exception.DuplicateException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;

/** Quản lý loại đồ uống (Lab 4 - Bài 4). */
public class CategoryService {
    private final CategoryDAO categoryDAO;
    private final DrinkDAO drinkDAO;

    public CategoryService() {
        this(new CategoryDAO(), new DrinkDAO());
    }

    public CategoryService(CategoryDAO categoryDAO, DrinkDAO drinkDAO) {
        this.categoryDAO = categoryDAO;
        this.drinkDAO = drinkDAO;
    }

    public List<Category> findAll() {
        return categoryDAO.findAll();
    }

    public Category findById(int id) {
        Category c = categoryDAO.findById(id);
        if (c == null) {
            throw new NotFoundException("Không tìm thấy loại đồ uống #" + id);
        }
        return c;
    }

    public int create(String name) {
        String clean = ValidationUtil.requireText(name, "Tên loại đồ uống", 100);
        if (categoryDAO.findByName(clean) != null) {
            throw new DuplicateException("Tên loại đồ uống đã tồn tại");
        }
        return categoryDAO.insert(new Category(null, clean));
    }

    public void update(int id, String name) {
        String clean = ValidationUtil.requireText(name, "Tên loại đồ uống", 100);
        findById(id);
        Category same = categoryDAO.findByName(clean);
        if (same != null && same.getId() != id) {
            throw new DuplicateException("Tên loại đồ uống đã tồn tại");
        }
        categoryDAO.update(new Category(id, clean));
    }

    /** Chỉ xóa được loại chưa có đồ uống nào (loại vừa tạo). */
    public void delete(int id) {
        findById(id);
        if (drinkDAO.countByCategory(id) > 0) {
            throw new ValidationException("Loại đồ uống đã có đồ uống, không thể xóa");
        }
        categoryDAO.delete(id);
    }
}

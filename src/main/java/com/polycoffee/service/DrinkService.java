package com.polycoffee.service;

import java.util.List;

import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Util.ValidationUtil;
import com.polycoffee.dto.Page;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;

/** Quản lý đồ uống: tìm kiếm + phân trang (Lab 5 - Bài 1) và CRUD. */
public class DrinkService {
    public static final long MAX_PRICE = 10_000_000L;

    private final DrinkDAO drinkDAO;
    private final CategoryDAO categoryDAO;
    private final BillDetailDAO billDetailDAO;

    public DrinkService() {
        this(new DrinkDAO(), new CategoryDAO(), new BillDetailDAO());
    }

    public DrinkService(DrinkDAO drinkDAO, CategoryDAO categoryDAO, BillDetailDAO billDetailDAO) {
        this.drinkDAO = drinkDAO;
        this.categoryDAO = categoryDAO;
        this.billDetailDAO = billDetailDAO;
    }

    /** Mỗi trang 10 đồ uống. Trang ngoài phạm vi được đưa về trang hợp lệ gần nhất. */
    public Page<Drink> search(String keyword, Integer categoryId, Boolean available, int page) {
        long total = drinkDAO.count(keyword, categoryId, available);
        int size = Page.DEFAULT_SIZE;
        int lastPage = total == 0 ? 1 : (int) ((total + size - 1) / size);
        int current = Math.min(Math.max(page, 1), lastPage);
        List<Drink> items = drinkDAO.search(keyword, categoryId, available, (current - 1) * size, size);
        return new Page<>(items, current, size, total);
    }

    public List<Drink> findAvailable() {
        return drinkDAO.findAvailable();
    }

    public Drink findById(int id) {
        Drink d = drinkDAO.findById(id);
        if (d == null) {
            throw new NotFoundException("Không tìm thấy đồ uống #" + id);
        }
        return d;
    }

    public int create(Drink drink) {
        validate(drink);
        return drinkDAO.insert(drink);
    }

    public void update(Drink drink) {
        findById(drink.getId());
        validate(drink);
        drinkDAO.update(drink);
    }

    /** Chỉ xóa được đồ uống chưa từng được bán. */
    public void delete(int id) {
        findById(id);
        if (billDetailDAO.countByDrink(id) > 0) {
            throw new ValidationException("Đồ uống đã được bán, không thể xóa (hãy chuyển sang ngừng bán)");
        }
        drinkDAO.delete(id);
    }

    private void validate(Drink d) {
        d.setName(ValidationUtil.requireText(d.getName(), "Tên đồ uống", 100));
        if (d.getUnitPrice() < 1 || d.getUnitPrice() > MAX_PRICE) {
            throw new ValidationException("Đơn giá phải từ 1 đến " + MAX_PRICE + " đồng");
        }
        if (d.getDiscount() < 0 || d.getDiscount() > 1) {
            throw new ValidationException("Giảm giá phải từ 0% đến 100%");
        }
        if (d.getCategoryId() == null || categoryDAO.findById(d.getCategoryId()) == null) {
            throw new ValidationException("Loại đồ uống không tồn tại");
        }
    }
}

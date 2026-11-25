package com.polycoffee.service;

import java.util.List;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.PasswordUtil;
import com.polycoffee.Util.ValidationUtil;
import com.polycoffee.dto.Page;
import com.polycoffee.exception.DuplicateException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;

/** Quản lý nhân viên: CRUD, tìm kiếm + phân trang, cấp lại mật khẩu (Lab 5 - Bài 2, 3). */
public class UserService {
    public static final int RANDOM_PASSWORD_LENGTH = 8;

    private final UserDAO userDAO;
    private final BillDAO billDAO;
    private final MailSender mailSender;

    public UserService() {
        this(new UserDAO(), new BillDAO(), new SmtpMailSender());
    }

    public UserService(UserDAO userDAO, BillDAO billDAO, MailSender mailSender) {
        this.userDAO = userDAO;
        this.billDAO = billDAO;
        this.mailSender = mailSender;
    }

    public Page<User> search(String name, String email, Boolean enabled, int page) {
        long total = userDAO.count(name, email, enabled);
        int size = Page.DEFAULT_SIZE;
        int lastPage = total == 0 ? 1 : (int) ((total + size - 1) / size);
        int current = Math.min(Math.max(page, 1), lastPage);
        List<User> items = userDAO.search(name, email, enabled, (current - 1) * size, size);
        return new Page<>(items, current, size, total);
    }

    public User findById(int id) {
        User u = userDAO.findById(id);
        if (u == null) {
            throw new NotFoundException("Không tìm thấy nhân viên #" + id);
        }
        return u;
    }

    public int create(User user, String rawPassword) {
        validate(user);
        ValidationUtil.requirePassword(rawPassword, "Mật khẩu");
        user.setManager(false);
        user.setPassword(PasswordUtil.hash(rawPassword));
        return userDAO.insert(user);
    }

    public void update(User user) {
        User current = findStaff(user.getId());
        validate(user);
        user.setManager(false);
        user.setPassword(current.getPassword());
        userDAO.update(user);
    }

    /** Chỉ xóa được nhân viên chưa có hóa đơn. */
    public void delete(int id) {
        findStaff(id);
        if (billDAO.countByUser(id) > 0) {
            throw new ValidationException("Nhân viên đã có hóa đơn, không thể xóa (hãy khóa tài khoản)");
        }
        userDAO.delete(id);
    }

    /**
     * Sinh mật khẩu ngẫu nhiên, gửi vào email nhân viên rồi mới lưu băm vào CSDL.
     * Gửi mail lỗi thì không đổi mật khẩu, nhân viên vẫn đăng nhập được bằng mật khẩu cũ.
     */
    public void resetPassword(int id) {
        User user = findStaff(id);
        String newPassword = PasswordUtil.randomPassword(RANDOM_PASSWORD_LENGTH);
        try {
            mailSender.send(user.getEmail(), "PolyCoffee - Mật khẩu mới",
                    "Xin chào " + user.getFullname() + ",\n\nMật khẩu mới của bạn là: " + newPassword
                    + "\nHãy đăng nhập và đổi lại mật khẩu ngay.\n\nPolyCoffee");
        } catch (RuntimeException e) {
            throw new ValidationException("Không gửi được email, mật khẩu chưa được đổi: " + e.getMessage());
        }
        userDAO.updatePassword(id, PasswordUtil.hash(newPassword));
    }

    private User findStaff(Integer id) {
        if (id == null) {
            throw new NotFoundException("Thiếu mã nhân viên");
        }
        User u = findById(id);
        if (u.isManager()) {
            throw new ValidationException("Không thể thao tác trên tài khoản quản lý");
        }
        return u;
    }

    private void validate(User u) {
        u.setFullname(ValidationUtil.requireText(u.getFullname(), "Họ tên", 100));
        u.setEmail(ValidationUtil.requireEmail(u.getEmail()));
        User same = userDAO.findByEmail(u.getEmail());
        if (same != null && !same.getId().equals(u.getId())) {
            throw new DuplicateException("Email đã được sử dụng");
        }
    }
}

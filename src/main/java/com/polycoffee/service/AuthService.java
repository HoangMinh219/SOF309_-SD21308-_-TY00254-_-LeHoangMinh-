package com.polycoffee.service;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.PasswordUtil;
import com.polycoffee.Util.ValidationUtil;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;

/** Y1: đăng nhập và đổi mật khẩu. */
public class AuthService {
    private final UserDAO userDAO;

    public AuthService() {
        this(new UserDAO());
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /** Trả về User khi đúng email + mật khẩu và tài khoản đang hoạt động. */
    public User login(String email, String password) {
        String cleanEmail = ValidationUtil.requireEmail(email);
        if (ValidationUtil.isBlank(password)) {
            throw new ValidationException("Mật khẩu không được để trống");
        }
        User user = userDAO.findByEmail(cleanEmail);
        if (user == null || !PasswordUtil.matches(password, user.getPassword())) {
            throw new ValidationException("Sai email hoặc mật khẩu");
        }
        if (!user.isEnabled()) {
            throw new ValidationException("Tài khoản đã bị khóa, vui lòng liên hệ quản lý");
        }
        return user;
    }

    public void changePassword(int userId, String oldPassword, String newPassword, String confirm) {
        ValidationUtil.requirePassword(oldPassword, "Mật khẩu hiện tại");
        ValidationUtil.requirePassword(newPassword, "Mật khẩu mới");
        if (!newPassword.equals(confirm)) {
            throw new ValidationException("Xác nhận mật khẩu không khớp");
        }
        if (newPassword.equals(oldPassword)) {
            throw new ValidationException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new NotFoundException("Không tìm thấy tài khoản");
        }
        if (!PasswordUtil.matches(oldPassword, user.getPassword())) {
            throw new ValidationException("Mật khẩu hiện tại không đúng");
        }
        userDAO.updatePassword(userId, PasswordUtil.hash(newPassword));
    }
}

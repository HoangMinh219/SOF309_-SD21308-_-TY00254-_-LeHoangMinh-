package com.polycoffee.controllers.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.PasswordUtil;
import com.polycoffee.controller.auth.AuthController;
import com.polycoffee.service.AuthService;
import com.polycoffee.support.Web;

/** TC_AUTH_03: đăng nhập sai (Controller + AuthService thật + UserDAO giả) -> forward login.jsp kèm thông báo lỗi. */
class TC_AUTH_03_LoginFailureForwardControllerTest {

    @ParameterizedTest(name = "email=\"{0}\", mật khẩu=\"{1}\" -> {2}")
    @CsvSource({
            "'', 123456, Email không được để trống",
            "abc, 123456, Email không đúng định dạng",
            "manager@polycoffee.com, '', Mật khẩu không được để trống",
            "manager@polycoffee.com, sai-mat-khau, Sai email hoặc mật khẩu",
            "nobody@polycoffee.com, 123456, Sai email hoặc mật khẩu",
            "staff3@polycoffee.com, 123456, Tài khoản đã bị khóa"
    })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("TC_AUTH_03: dữ liệu đăng nhập sai -> forward login.jsp, có lỗi, không lưu session")
    void invalidLoginForwardsToLoginPage(String email, String password, String expectedMessage) throws Exception {
        // Chuẩn bị: UserDAO giả có 1 quản lý đang hoạt động và 1 nhân viên bị khóa (mật khẩu 123456)
        String hash = PasswordUtil.hash("123456");
        UserDAO userDAO = mock(UserDAO.class);
        when(userDAO.findByEmail("manager@polycoffee.com"))
                .thenReturn(new User(1, "Quản lý", "manager@polycoffee.com", hash, true, true));
        when(userDAO.findByEmail("staff3@polycoffee.com"))
                .thenReturn(new User(4, "Nhân viên nghỉ", "staff3@polycoffee.com", hash, false, false));
        Web web = Web.post("/login", "email", email, "password", password);

        // Thực hiện
        web.run(new AuthController(new AuthService(userDAO)));

        // Kiểm tra
        assertEquals("/WEB-INF/views/auth/login.jsp", web.forwardedTo());
        assertTrue(web.<String>attr("error").contains(expectedMessage));
        assertEquals(email, web.attr("email"));
        assertNull(web.sessionAttr("user"));
        assertNull(web.redirectedTo());
    }
}

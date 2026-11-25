package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.UserDAO;
import com.polycoffee.Entity.User;
import com.polycoffee.Util.PasswordUtil;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.MailSender;
import com.polycoffee.service.UserService;

/** TC_STAFF_03: UserService.create kiểm tra họ tên, email, mật khẩu (giá trị biên) trước khi lưu. */
class TC_STAFF_03_CreateStaffValidationTest {

    private final UserDAO userDAO = mock(UserDAO.class);
    private final UserService service = new UserService(userDAO, mock(BillDAO.class), mock(MailSender.class));

    TC_STAFF_03_CreateStaffValidationTest() {
        when(userDAO.findByEmail(any())).thenReturn(null);
    }

    @ParameterizedTest(name = "[{index}] fullname=\"{0}\", email=\"{1}\", password=\"{2}\" -> \"{3}\"")
    @DisplayName("TC_STAFF_03: dữ liệu ngắn không hợp lệ -> ValidationException, insert không được gọi")
    @CsvSource({
            "'',                  an@polycoffee.com, abc123, Họ tên không được để trống",
            "Nguyễn An,           abc,               abc123, Email không đúng định dạng",
            "Nguyễn An,           '',                abc123, Email không được để trống",
            "Nguyễn An,           an@polycoffee.com, abcde,  Mật khẩu phải từ 6 đến 50 ký tự"
    })
    void shortInvalidDataIsRejected(String fullname, String email, String password, String message) {
        User user = new User(null, fullname, email, null, false, true);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(user, password));

        assertEquals(message, ex.getMessage());
        verify(userDAO, never()).insert(any());
    }

    static Stream<Arguments> longInvalidData() {
        return Stream.of(
                Arguments.of("A".repeat(101), "an@polycoffee.com", "abc123", "Họ tên tối đa 100 ký tự"),
                Arguments.of("Nguyễn An", "an@polycoffee.com", "p".repeat(51), "Mật khẩu phải từ 6 đến 50 ký tự"));
    }

    @ParameterizedTest(name = "[{index}] -> \"{3}\"")
    @MethodSource("longInvalidData")
    @DisplayName("TC_STAFF_03: họ tên 101 ký tự / mật khẩu 51 ký tự -> ValidationException, insert không được gọi")
    void overLongDataIsRejected(String fullname, String email, String password, String message) {
        User user = new User(null, fullname, email, null, false, true);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(user, password));

        assertEquals(message, ex.getMessage());
        verify(userDAO, never()).insert(any());
    }

    @Test
    @DisplayName("TC_STAFF_03: mật khẩu 6 ký tự hợp lệ -> insert được gọi, lưu SHA-256, manager=false")
    void sixCharPasswordIsAcceptedAndHashed() {
        User user = new User(null, "Nguyễn An", "an@polycoffee.com", null, true, true);
        when(userDAO.insert(any())).thenReturn(10);

        int id = service.create(user, "abc123");

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userDAO).insert(saved.capture());
        assertEquals(10, id);
        assertNotEquals("abc123", saved.getValue().getPassword());
        assertEquals(PasswordUtil.hash("abc123"), saved.getValue().getPassword());
        assertEquals(64, saved.getValue().getPassword().length());
        assertFalse(saved.getValue().isManager());
    }

    @Test
    @DisplayName("TC_STAFF_03: họ tên 100 ký tự (biên trên) vẫn hợp lệ")
    void hundredCharFullnameIsAccepted() {
        User user = new User(null, "A".repeat(100), "an@polycoffee.com", null, false, true);

        service.create(user, "abc123");

        verify(userDAO).insert(user);
    }

    @Test
    @DisplayName("TC_STAFF_03: mật khẩu 50 ký tự (biên trên) vẫn hợp lệ")
    void fiftyCharPasswordIsAccepted() {
        User user = new User(null, "Nguyễn An", "an@polycoffee.com", null, false, true);

        service.create(user, "p".repeat(50));

        verify(userDAO).insert(user);
        assertEquals(PasswordUtil.hash("p".repeat(50)), user.getPassword());
    }
}

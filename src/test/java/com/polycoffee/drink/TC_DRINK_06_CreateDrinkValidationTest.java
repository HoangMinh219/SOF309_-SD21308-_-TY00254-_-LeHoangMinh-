package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.Entity.Drink;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.DrinkService;

/** TC_DRINK_06: validate đơn giá (1..10000000), giảm giá (0..1) và tên khi tạo đồ uống - phân tích giá trị biên. */
class TC_DRINK_06_CreateDrinkValidationTest {
    private DrinkDAO drinkDAO;
    private DrinkService service;

    @BeforeEach
    void setUp() {
        drinkDAO = mock(DrinkDAO.class);
        CategoryDAO categoryDAO = mock(CategoryDAO.class);
        when(categoryDAO.findById(1)).thenReturn(new Category(1, "Cà phê"));
        service = new DrinkService(drinkDAO, categoryDAO, mock(BillDetailDAO.class));
    }

    private static Drink drink(String name, long price, double discount) {
        return new Drink(null, name, null, price, discount, true, 1);
    }

    @ParameterizedTest(name = "giá={0}, giảm={1} -> hợp lệ")
    @CsvSource({"1, 0", "10000000, 1", "20000, 0", "20000, 0.5"})
    @DisplayName("TC_DRINK_06: giá trị biên hợp lệ -> gọi DrinkDAO.insert")
    void validBoundaryInsertsDrink(long price, double discount) {
        Drink d = drink("Cà phê sữa", price, discount);
        when(drinkDAO.insert(d)).thenReturn(7);

        int id = assertDoesNotThrow(() -> service.create(d));

        assertEquals(7, id);
        verify(drinkDAO).insert(d);
    }

    @ParameterizedTest(name = "giá={0}, giảm={1} -> \"{2}\"")
    @CsvSource(delimiter = '|', value = {
            "0|0|Đơn giá phải từ 1 đến 10000000 đồng",
            "-1|0|Đơn giá phải từ 1 đến 10000000 đồng",
            "10000001|0|Đơn giá phải từ 1 đến 10000000 đồng",
            "20000|-0.01|Giảm giá phải từ 0% đến 100%",
            "20000|1.01|Giảm giá phải từ 0% đến 100%"
    })
    @DisplayName("TC_DRINK_06: đơn giá / giảm giá ngoài biên -> ValidationException, không insert")
    void invalidPriceOrDiscountRejected(long price, double discount, String message) {
        Drink d = drink("Cà phê sữa", price, discount);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(d));

        assertEquals(message, ex.getMessage());
        verify(drinkDAO, never()).insert(any());
    }

    static Object[][] invalidNames() {
        return new Object[][] {
                {null, "Tên đồ uống không được để trống"},
                {"", "Tên đồ uống không được để trống"},
                {"   ", "Tên đồ uống không được để trống"},
                {"a".repeat(101), "Tên đồ uống tối đa 100 ký tự"}
        };
    }

    @ParameterizedTest(name = "[{index}] tên không hợp lệ -> \"{1}\"")
    @MethodSource("invalidNames")
    @DisplayName("TC_DRINK_06: tên rỗng hoặc dài 101 ký tự -> ValidationException, không insert")
    void invalidNameRejected(String name, String message) {
        Drink d = drink(name, 20000, 0);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(d));

        assertTrue(ex.getMessage().contains(message), ex.getMessage());
        verify(drinkDAO, never()).insert(any());
    }

    @org.junit.jupiter.api.Test
    @DisplayName("TC_DRINK_06: tên đúng 100 ký tự là hợp lệ -> insert")
    void nameOfExactly100CharsAccepted() {
        Drink d = drink("a".repeat(100), 20000, 0);

        assertDoesNotThrow(() -> service.create(d));

        verify(drinkDAO).insert(d);
    }
}

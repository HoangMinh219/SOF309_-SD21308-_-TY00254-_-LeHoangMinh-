package com.polycoffee.category;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Category;
import com.polycoffee.exception.ValidationException;
import com.polycoffee.service.CategoryService;

/** TC_CAT_05: CategoryService.create kiểm tra tên: rỗng, khoảng trắng, biên 100/101 ký tự và trim. */
class TC_CAT_05_NameValidationTest {

    private final CategoryDAO categoryDAO = mock(CategoryDAO.class);
    private final DrinkDAO drinkDAO = mock(DrinkDAO.class);
    private final CategoryService service = new CategoryService(categoryDAO, drinkDAO);

    @ParameterizedTest(name = "[{index}] tên=''{0}'' -> không được để trống")
    @DisplayName("TC_CAT_05: tên rỗng / toàn khoảng trắng -> ValidationException 'không được để trống'")
    @CsvSource({"''", "'   '"})
    void blankNameRejected(String name) {
        when(categoryDAO.findByName(any())).thenReturn(null);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(name));

        assertTrue(ex.getMessage().contains("Tên loại đồ uống không được để trống"), ex.getMessage());
        verify(categoryDAO, never()).insert(any());
        verify(categoryDAO, never()).update(any());
    }

    @Test
    @DisplayName("TC_CAT_05: tên null -> ValidationException 'không được để trống'")
    void nullNameRejected() {
        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(null));

        assertTrue(ex.getMessage().contains("Tên loại đồ uống không được để trống"), ex.getMessage());
        verify(categoryDAO, never()).insert(any());
    }

    @Test
    @DisplayName("TC_CAT_05: tên 101 ký tự -> ValidationException 'tối đa 100 ký tự'")
    void tooLongNameRejected() {
        String name = "a".repeat(101);
        when(categoryDAO.findByName(any())).thenReturn(null);

        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(name));

        assertTrue(ex.getMessage().contains("tối đa 100 ký tự"), ex.getMessage());
        assertEquals("Tên loại đồ uống tối đa 100 ký tự", ex.getMessage());
        verify(categoryDAO, never()).insert(any());
    }

    static Stream<Arguments> acceptedNames() {
        return Stream.of(
                Arguments.of("a".repeat(100), "a".repeat(100)),
                Arguments.of("  Trà  ", "Trà"));
    }

    @ParameterizedTest(name = "[{index}] hợp lệ -> lưu thành ''{1}''")
    @DisplayName("TC_CAT_05: 100 ký tự hợp lệ; '  Trà  ' được trim thành 'Trà' trước khi insert")
    @MethodSource("acceptedNames")
    void validNameInsertedTrimmed(String input, String expectedSaved) {
        when(categoryDAO.findByName(any())).thenReturn(null);
        when(categoryDAO.insert(any())).thenReturn(7);

        int id = service.create(input);

        verify(categoryDAO).findByName(expectedSaved);
        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryDAO).insert(captor.capture());
        assertEquals(expectedSaved, captor.getValue().getName());
        assertNull(captor.getValue().getId());
        assertEquals(7, id);
    }
}

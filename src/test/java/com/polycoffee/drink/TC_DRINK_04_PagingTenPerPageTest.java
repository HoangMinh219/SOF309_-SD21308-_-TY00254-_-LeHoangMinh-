package com.polycoffee.drink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.CategoryDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Drink;
import com.polycoffee.dto.Page;
import com.polycoffee.service.DrinkService;

/** TC_DRINK_04: phân trang 10 đồ uống / trang với tổng 25 đồ uống; trang ngoài phạm vi được kẹp lại. */
class TC_DRINK_04_PagingTenPerPageTest {
    private DrinkDAO drinkDAO;
    private DrinkService service;

    @BeforeEach
    void setUp() {
        drinkDAO = mock(DrinkDAO.class);
        service = new DrinkService(drinkDAO, mock(CategoryDAO.class), mock(BillDetailDAO.class));
    }

    @ParameterizedTest(name = "page={0} -> trang {1}, offset {2}")
    @CsvSource({
            "1, 1, 0",
            "3, 3, 20",
            "99, 3, 20",
            "0, 1, 0",
            "-5, 1, 0"
    })
    @DisplayName("TC_DRINK_04: tổng 25 đồ uống -> pageSize=10, totalPages=3, offset và trang được kẹp đúng")
    void pagingClampsPageAndComputesOffset(int requested, int expectedPage, int expectedOffset) {
        List<Drink> items = List.of(new Drink(1, "A", null, 10000, 0, true, 1));
        when(drinkDAO.count("", null, null)).thenReturn(25L);
        when(drinkDAO.search("", null, null, expectedOffset, 10)).thenReturn(items);

        Page<Drink> page = service.search("", null, null, requested);

        assertEquals(10, page.getPageSize());
        assertEquals(3, page.getTotalPages());
        assertEquals(25L, page.getTotalItems());
        assertEquals(expectedPage, page.getPage());
        assertSame(items, page.getItems());
        verify(drinkDAO).search("", null, null, expectedOffset, 10);
    }

    @org.junit.jupiter.api.Test
    @DisplayName("TC_DRINK_04: không có đồ uống nào -> 1 trang, offset 0")
    void emptyResultHasOnePage() {
        when(drinkDAO.count("", null, null)).thenReturn(0L);
        when(drinkDAO.search("", null, null, 0, 10)).thenReturn(List.of());

        Page<Drink> page = service.search("", null, null, 5);

        assertEquals(1, page.getTotalPages());
        assertEquals(1, page.getPage());
        verify(drinkDAO).search("", null, null, 0, 10);
    }
}

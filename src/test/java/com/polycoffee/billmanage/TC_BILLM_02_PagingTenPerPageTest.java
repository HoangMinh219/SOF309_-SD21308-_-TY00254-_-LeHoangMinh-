package com.polycoffee.billmanage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.Page;
import com.polycoffee.service.BillService;
import com.polycoffee.support.Web;

/** TC_BILLM_02: BillService.listAll phân trang 10 hóa đơn mỗi trang, kẹp số trang vào [1, totalPages]. */
class TC_BILLM_02_PagingTenPerPageTest {

    private final BillDAO billDAO = mock(BillDAO.class);
    private final BillService service = new BillService(billDAO, mock(BillDetailDAO.class), mock(DrinkDAO.class));

    @ParameterizedTest(name = "page={0} -> trang {1}, offset {2}")
    @CsvSource({
            "1,  1, 0",
            "3,  3, 20",
            "99, 3, 20",
            "0,  1, 0"
    })
    @DisplayName("TC_BILLM_02: tổng 23 hóa đơn -> pageSize=10, totalPages=3, kẹp page và tính offset")
    void clampsPageAndComputesOffset(int requested, int expectedPage, int expectedOffset) {
        List<BillSummary> rows = Collections.singletonList(new BillSummary());
        when(billDAO.countAll()).thenReturn(23L);
        when(billDAO.findAll(expectedOffset, 10)).thenReturn(rows);

        Page<BillSummary> page = service.listAll(Web.manager(), requested);

        assertEquals(10, page.getPageSize());
        assertEquals(3, page.getTotalPages());
        assertEquals(23, page.getTotalItems());
        assertEquals(expectedPage, page.getPage());
        assertEquals(rows, page.getItems());
        verify(billDAO).findAll(expectedOffset, 10);
    }

    @Test
    @DisplayName("TC_BILLM_02: tổng 0 hóa đơn -> totalPages=1, page=1")
    void zeroBillsGivesSinglePage() {
        when(billDAO.countAll()).thenReturn(0L);
        when(billDAO.findAll(0, 10)).thenReturn(Collections.emptyList());

        Page<BillSummary> page = service.listAll(Web.manager(), 5);

        assertEquals(1, page.getTotalPages());
        assertEquals(1, page.getPage());
        assertEquals(10, page.getPageSize());
        assertEquals(0, page.getTotalItems());
        verify(billDAO).findAll(0, 10);
    }
}

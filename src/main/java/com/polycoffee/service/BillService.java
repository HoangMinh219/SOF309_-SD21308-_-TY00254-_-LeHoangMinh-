package com.polycoffee.service;

import java.time.LocalDateTime;
import java.util.List;

import com.polycoffee.DAO.BillDAO;
import com.polycoffee.DAO.BillDetailDAO;
import com.polycoffee.DAO.DrinkDAO;
import com.polycoffee.Entity.Bill;
import com.polycoffee.Entity.BillDetail;
import com.polycoffee.Entity.Drink;
import com.polycoffee.Entity.User;
import com.polycoffee.constant.BillStatus;
import com.polycoffee.dto.BillLine;
import com.polycoffee.dto.BillSummary;
import com.polycoffee.dto.BillView;
import com.polycoffee.dto.Page;
import com.polycoffee.exception.ForbiddenException;
import com.polycoffee.exception.NotFoundException;
import com.polycoffee.exception.ValidationException;

/** Phiếu bán hàng của nhân viên và quản lý hóa đơn của quản lý (Lab 6 - Bài 1). */
public class BillService {
    private final BillDAO billDAO;
    private final BillDetailDAO detailDAO;
    private final DrinkDAO drinkDAO;

    public BillService() {
        this(new BillDAO(), new BillDetailDAO(), new DrinkDAO());
    }

    public BillService(BillDAO billDAO, BillDetailDAO detailDAO, DrinkDAO drinkDAO) {
        this.billDAO = billDAO;
        this.detailDAO = detailDAO;
        this.drinkDAO = drinkDAO;
    }

    /** Tạo phiếu bán hàng mới ở trạng thái đang xử lý, trả về id. */
    public long createBill(User actor) {
        return billDAO.insert(new Bill(null, actor.getId(), null, null, BillStatus.OPEN));
    }

    /** Xem hóa đơn: quản lý xem tất cả, nhân viên chỉ xem hóa đơn của mình. */
    public BillView getBill(long billId, User actor) {
        BillSummary bill = load(billId, actor);
        List<BillLine> lines = detailDAO.findLinesByBill(billId);
        return new BillView(bill, lines);
    }

    public void addItem(long billId, int drinkId, int quantity, User actor) {
        checkQuantity(quantity);
        requireOpen(load(billId, actor));
        Drink drink = drinkDAO.findById(drinkId);
        if (drink == null) {
            throw new NotFoundException("Không tìm thấy đồ uống #" + drinkId);
        }
        if (!drink.isAvailable()) {
            throw new ValidationException("Đồ uống \"" + drink.getName() + "\" đã ngừng bán");
        }
        BillDetail existing = detailDAO.findByBillAndDrink(billId, drinkId);
        if (existing == null) {
            detailDAO.insert(new BillDetail(null, billId, drinkId, drink.getUnitPrice(), drink.getDiscount(), quantity));
        } else {
            detailDAO.updateQuantity(billId, drinkId, existing.getQuantity() + quantity);
        }
    }

    public void setQuantity(long billId, int drinkId, int quantity, User actor) {
        checkQuantity(quantity);
        requireOpen(load(billId, actor));
        if (detailDAO.findByBillAndDrink(billId, drinkId) == null) {
            throw new NotFoundException("Đồ uống không có trong hóa đơn");
        }
        detailDAO.updateQuantity(billId, drinkId, quantity);
    }

    public void removeItem(long billId, int drinkId, User actor) {
        requireOpen(load(billId, actor));
        if (detailDAO.findByBillAndDrink(billId, drinkId) == null) {
            throw new NotFoundException("Đồ uống không có trong hóa đơn");
        }
        detailDAO.delete(billId, drinkId);
    }

    /** Thu tiền và đóng phiếu. */
    public void pay(long billId, User actor) {
        requireOpen(load(billId, actor));
        requireHasLines(billId);
        billDAO.updateStatus(billId, BillStatus.PAID, LocalDateTime.now());
    }

    /** Nhân viên hủy phiếu chưa thanh toán. */
    public void cancel(long billId, User actor) {
        requireOpen(load(billId, actor));
        billDAO.updateStatus(billId, BillStatus.CANCELLED, null);
    }

    /** Quản lý hủy đơn hàng (Lab 6 - Bài 1): hủy được hóa đơn chưa hủy. */
    public void cancelByManager(long billId, User actor) {
        requireManager(actor);
        BillSummary bill = load(billId, actor);
        if (bill.getStatus() == BillStatus.CANCELLED) {
            throw new ValidationException("Hóa đơn đã được hủy trước đó");
        }
        billDAO.updateStatus(billId, BillStatus.CANCELLED, bill.getCheckoutAt());
    }

    /** Lịch sử bán hàng của chính người dùng, 10 hóa đơn mỗi trang. */
    public Page<BillSummary> history(User actor, int page) {
        long total = billDAO.countByUser(actor.getId());
        int current = clamp(page, total);
        return new Page<>(billDAO.findByUser(actor.getId(), (current - 1) * Page.DEFAULT_SIZE, Page.DEFAULT_SIZE),
                current, Page.DEFAULT_SIZE, total);
    }

    /** Danh sách tất cả hóa đơn cho quản lý, 10 hóa đơn mỗi trang. */
    public Page<BillSummary> listAll(User actor, int page) {
        requireManager(actor);
        long total = billDAO.countAll();
        int current = clamp(page, total);
        return new Page<>(billDAO.findAll((current - 1) * Page.DEFAULT_SIZE, Page.DEFAULT_SIZE),
                current, Page.DEFAULT_SIZE, total);
    }

    private int clamp(int page, long total) {
        int last = total == 0 ? 1 : (int) ((total + Page.DEFAULT_SIZE - 1) / Page.DEFAULT_SIZE);
        return Math.min(Math.max(page, 1), last);
    }

    private BillSummary load(long billId, User actor) {
        BillSummary bill = billDAO.findSummaryById(billId);
        if (bill == null) {
            throw new NotFoundException("Không tìm thấy hóa đơn #" + billId);
        }
        if (!actor.isManager() && !bill.getUserId().equals(actor.getId())) {
            throw new ForbiddenException("Bạn không có quyền với hóa đơn này");
        }
        return bill;
    }

    private void requireManager(User actor) {
        if (!actor.isManager()) {
            throw new ForbiddenException("Chỉ quản lý mới được thực hiện thao tác này");
        }
    }

    private void requireOpen(BillSummary bill) {
        if (bill.getStatus() != BillStatus.OPEN) {
            throw new ValidationException("Hóa đơn \"" + BillStatus.label(bill.getStatus()) + "\" không thể chỉnh sửa");
        }
    }

    private void requireHasLines(long billId) {
        if (detailDAO.findLinesByBill(billId).isEmpty()) {
            throw new ValidationException("Hóa đơn chưa có đồ uống nào");
        }
    }

    private void checkQuantity(int quantity) {
        if (quantity < 1) {
            throw new ValidationException("Số lượng phải lớn hơn 0");
        }
    }
}

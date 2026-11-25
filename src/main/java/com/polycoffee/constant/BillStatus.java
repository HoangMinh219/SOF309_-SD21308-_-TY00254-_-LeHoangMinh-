package com.polycoffee.constant;

/** Trạng thái hóa đơn, khớp CHECK (status IN (0,1,2)) trong CSDL. */
public final class BillStatus {
    public static final int OPEN = 0;
    public static final int PAID = 1;
    public static final int CANCELLED = 2;

    private BillStatus() {}

    public static String label(int status) {
        switch (status) {
            case OPEN: return "Đang xử lý";
            case PAID: return "Đã thanh toán";
            case CANCELLED: return "Đã hủy";
            default: return "Không xác định";
        }
    }
}

package com.polycoffee.dto;

import java.util.List;

/** Một trang kết quả. Số trang bắt đầu từ 1. */
public class Page<T> {
    public static final int DEFAULT_SIZE = 10;

    private final List<T> items;
    private final int page;
    private final int pageSize;
    private final long totalItems;

    public Page(List<T> items, int page, int pageSize, long totalItems) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }
    public long getTotalItems() { return totalItems; }

    public int getTotalPages() {
        return totalItems == 0 ? 1 : (int) ((totalItems + pageSize - 1) / pageSize);
    }
}

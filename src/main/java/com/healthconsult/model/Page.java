package com.healthconsult.model;

import java.util.List;

/** One page of a longer list. The requested page number is clamped, so a bad ?page= value never fails. */
public final class Page<T> {

    public static final int DEFAULT_SIZE = 10;

    private final List<T> items;
    private final int page;
    private final int size;
    private final int totalItems;

    private Page(List<T> items, int page, int size, int totalItems) {
        this.items = items;
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
    }

    public static <T> Page<T> of(List<T> all, int requestedPage, int size) {
        int pageSize = Math.max(1, size);
        int total = all.size();
        int pages = Math.max(1, (total + pageSize - 1) / pageSize);
        int page = Math.min(Math.max(1, requestedPage), pages);
        int from = (page - 1) * pageSize;
        int to = Math.min(total, from + pageSize);
        return new Page<>(List.copyOf(all.subList(from, to)), page, pageSize, total);
    }

    /** Reads a page number from request text; anything that is not a positive number means page 1. */
    public static int parse(String text) {
        try {
            return Math.max(1, Integer.parseInt(text == null ? "" : text.trim()));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    public List<T> getItems() { return items; }
    public int getPage() { return page; }
    public int getSize() { return size; }
    public int getTotalItems() { return totalItems; }
    public int getTotalPages() { return Math.max(1, (totalItems + size - 1) / size); }
    public boolean isHasPrevious() { return page > 1; }
    public boolean isHasNext() { return page < getTotalPages(); }
    /** 1-based number of the first item shown, 0 when the list is empty. */
    public int getFirstShown() { return totalItems == 0 ? 0 : (page - 1) * size + 1; }
    public int getLastShown() { return Math.min(totalItems, page * size); }
}

package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.model.Page;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PageTest {

    private static List<Integer> numbers(int n) {
        List<Integer> out = new ArrayList<>();
        for (int i = 1; i <= n; i++) out.add(i);
        return out;
    }

    @Test
    void firstPageHoldsTheFirstItems() {
        Page<Integer> p = Page.of(numbers(25), 1, 10);
        assertEquals(10, p.getItems().size());
        assertEquals(1, (int) p.getItems().get(0));
        assertEquals(3, p.getTotalPages());
        assertFalse(p.isHasPrevious());
        assertTrue(p.isHasNext());
        assertEquals(1, p.getFirstShown());
        assertEquals(10, p.getLastShown());
    }

    @Test
    void lastPageHoldsTheRemainder() {
        Page<Integer> p = Page.of(numbers(25), 3, 10);
        assertEquals(5, p.getItems().size());
        assertEquals(21, (int) p.getItems().get(0));
        assertTrue(p.isHasPrevious());
        assertFalse(p.isHasNext());
        assertEquals(21, p.getFirstShown());
        assertEquals(25, p.getLastShown());
    }

    @Test
    void outOfRangePageNumbersAreClamped() {
        assertEquals(3, Page.of(numbers(25), 99, 10).getPage());
        assertEquals(1, Page.of(numbers(25), 0, 10).getPage());
        assertEquals(1, Page.of(numbers(25), -4, 10).getPage());
    }

    @Test
    void emptyListIsOneEmptyPage() {
        Page<Integer> p = Page.of(new ArrayList<Integer>(), 1, 10);
        assertEquals(0, p.getItems().size());
        assertEquals(1, p.getTotalPages());
        assertEquals(0, p.getFirstShown());
        assertFalse(p.isHasNext());
    }

    @Test
    void exactMultipleDoesNotCreateAnExtraPage() {
        assertEquals(2, Page.of(numbers(20), 1, 10).getTotalPages());
    }

    @Test
    void parseTurnsBadTextIntoPageOne() {
        assertEquals(1, Page.parse(null));
        assertEquals(1, Page.parse("abc"));
        assertEquals(1, Page.parse("-3"));
        assertEquals(1, Page.parse(""));
        assertEquals(4, Page.parse(" 4 "));
    }
}

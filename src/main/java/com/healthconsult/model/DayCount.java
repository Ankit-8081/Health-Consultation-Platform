package com.healthconsult.model;

import java.time.LocalDate;

/** Bookings made on one day, plus the bar width (integer 0 to 100) relative to the busiest day shown. */
public final class DayCount {

    private final LocalDate date;
    private final int count;
    private final int percent;

    public DayCount(LocalDate date, int count, int percent) {
        this.date = date;
        this.count = count;
        this.percent = Math.max(0, Math.min(100, percent));
    }

    public LocalDate getDate() { return date; }
    public int getCount() { return count; }
    public int getPercent() { return percent; }
}

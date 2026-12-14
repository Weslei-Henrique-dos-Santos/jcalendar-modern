/*
 * Original Copyright (C) 2006 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 using java.time internally.
 */
package com.toedter.calendar;

import com.toedter.calendar.core.JavaTimeConverters;
import java.time.LocalDate;
import java.util.Date;

public class DateUtil {

    protected LocalDate minSelectableDate = LocalDate.of(1, 1, 1);
    protected LocalDate maxSelectableDate = LocalDate.of(9999, 12, 31);

    public Date setMinSelectableDate(Date min) {
        this.minSelectableDate = min != null ? JavaTimeConverters.toLocalDate(min) : LocalDate.of(1, 1, 1);
        return getMinSelectableDate();
    }

    public Date setMaxSelectableDate(Date max) {
        this.maxSelectableDate = max != null ? JavaTimeConverters.toLocalDate(max) : LocalDate.of(9999, 12, 31);
        return getMaxSelectableDate();
    }

    public void setSelectableDateRange(Date min, Date max) {
        setMinSelectableDate(min);
        setMaxSelectableDate(max);
    }

    public Date getMinSelectableDate() {
        return JavaTimeConverters.toLegacyDate(minSelectableDate);
    }

    public Date getMaxSelectableDate() {
        return JavaTimeConverters.toLegacyDate(maxSelectableDate);
    }

    public LocalDate getMinSelectableLocalDate() {
        return minSelectableDate;
    }

    public LocalDate getMaxSelectableLocalDate() {
        return maxSelectableDate;
    }

    public boolean checkDate(Date date) {
        if (date == null) {
            return true;
        }
        return checkLocalDate(JavaTimeConverters.toLocalDate(date));
    }

    public boolean checkLocalDate(LocalDate localDate) {
        if (localDate == null) {
            return true;
        }
        return !localDate.isBefore(minSelectableDate) && !localDate.isAfter(maxSelectableDate);
    }
}

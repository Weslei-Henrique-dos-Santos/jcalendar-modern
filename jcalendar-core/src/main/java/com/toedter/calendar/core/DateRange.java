/*
 * JCalendar Modern - Immutable DateRange Value Object
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.core;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;

/**
 * Immutable value object representing an inclusive range of {@link LocalDate} values.
 */
public record DateRange(LocalDate startDate, LocalDate endDate) {

    public DateRange {
        Objects.requireNonNull(startDate, "startDate must not be null");
        Objects.requireNonNull(endDate, "endDate must not be null");
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "endDate (" + endDate + ") cannot be before startDate (" + startDate + ")");
        }
    }

    public static DateRange of(LocalDate start, LocalDate end) {
        return new DateRange(start, end);
    }

    public static DateRange singleDay(LocalDate date) {
        return new DateRange(date, date);
    }

    public long totalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }

    public long businessDays(HolidayProvider holidayProvider) {
        long count = 0;
        LocalDate cursor = startDate;
        while (!cursor.isAfter(endDate)) {
            DayOfWeek dow = cursor.getDayOfWeek();
            boolean weekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
            boolean holiday = holidayProvider != null && holidayProvider.isHoliday(cursor);
            if (!weekend && !holiday) {
                count++;
            }
            cursor = cursor.plusDays(1);
        }
        return count;
    }

    public boolean contains(LocalDate date) {
        if (date == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public boolean overlaps(DateRange other) {
        Objects.requireNonNull(other, "other must not be null");
        return !this.endDate.isBefore(other.startDate) && !other.endDate.isBefore(this.startDate);
    }

    public enum QuickPreset {
        TODAY,
        YESTERDAY,
        LAST_7_DAYS,
        LAST_15_DAYS,
        LAST_30_DAYS,
        THIS_MONTH,
        PREVIOUS_MONTH,
        THIS_YEAR,
        PREVIOUS_YEAR,
        CUSTOM;

        public DateRange resolve(LocalDate referenceDate) {
            LocalDate ref = Objects.requireNonNull(referenceDate, "referenceDate must not be null");
            return switch (this) {
                case TODAY -> DateRange.singleDay(ref);
                case YESTERDAY -> DateRange.singleDay(ref.minusDays(1));
                case LAST_7_DAYS -> new DateRange(ref.minusDays(6), ref);
                case LAST_15_DAYS -> new DateRange(ref.minusDays(14), ref);
                case LAST_30_DAYS -> new DateRange(ref.minusDays(29), ref);
                case THIS_MONTH -> new DateRange(
                        ref.with(TemporalAdjusters.firstDayOfMonth()),
                        ref.with(TemporalAdjusters.lastDayOfMonth()));
                case PREVIOUS_MONTH -> {
                    LocalDate prev = ref.minusMonths(1);
                    yield new DateRange(
                            prev.with(TemporalAdjusters.firstDayOfMonth()),
                            prev.with(TemporalAdjusters.lastDayOfMonth()));
                }
                case THIS_YEAR -> new DateRange(
                        ref.with(TemporalAdjusters.firstDayOfYear()),
                        ref.with(TemporalAdjusters.lastDayOfYear()));
                case PREVIOUS_YEAR -> {
                    LocalDate prevYear = ref.minusYears(1);
                    yield new DateRange(
                            prevYear.with(TemporalAdjusters.firstDayOfYear()),
                            prevYear.with(TemporalAdjusters.lastDayOfYear()));
                }
                case CUSTOM -> DateRange.singleDay(ref);
            };
        }
    }
}

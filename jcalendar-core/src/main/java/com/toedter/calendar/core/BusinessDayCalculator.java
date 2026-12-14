/*
 * JCalendar Modern - Business Day & Legal Deadline Calculator (CPC Art. 219 & Art. 220)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.core;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Utility for calculating business days and procedural deadlines under Brazilian
 * CPC Art. 219 (business days only) and CPC Art. 220 (optional judicial recess
 * suspension from December 20 through January 20 inclusive).
 */
public final class BusinessDayCalculator {

    private BusinessDayCalculator() {
    }

    public static boolean isWeekend(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        DayOfWeek dow = date.getDayOfWeek();
        return dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY;
    }

    /**
     * Checks whether {@code date} falls within the Brazilian judicial recess
     * defined by CPC Art. 220 (December 20 through January 20, inclusive).
     */
    public static boolean isJudicialRecess(LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        MonthDay md = MonthDay.from(date);
        return !md.isBefore(MonthDay.of(12, 20)) || !md.isAfter(MonthDay.of(1, 20));
    }

    public static boolean isBusinessDay(LocalDate date, HolidayProvider holidayProvider) {
        return isBusinessDay(date, holidayProvider, false);
    }

    public static boolean isBusinessDay(
            LocalDate date,
            HolidayProvider holidayProvider,
            boolean suspendJudicialRecess
    ) {
        Objects.requireNonNull(date, "date must not be null");
        if (isWeekend(date)) {
            return false;
        }
        if (suspendJudicialRecess && isJudicialRecess(date)) {
            return false;
        }
        return holidayProvider == null || !holidayProvider.isHoliday(date);
    }

    /**
     * Returns the same date if it is already a business day, otherwise advances
     * to the next available business day.
     */
    public static LocalDate nextOrSameBusinessDay(LocalDate date, HolidayProvider holidayProvider) {
        return nextOrSameBusinessDay(date, holidayProvider, false);
    }

    public static LocalDate nextOrSameBusinessDay(
            LocalDate date,
            HolidayProvider holidayProvider,
            boolean suspendJudicialRecess
    ) {
        LocalDate cursor = Objects.requireNonNull(date, "date must not be null");
        while (!isBusinessDay(cursor, holidayProvider, suspendJudicialRecess)) {
            cursor = cursor.plusDays(1);
        }
        return cursor;
    }

    /**
     * Computes a legal deadline starting after {@code publicationDate}, adding
     * {@code businessDays} business days while skipping weekends and holidays.
     */
    public static DeadlineResult calculateDeadline(
            LocalDate publicationDate,
            int businessDays,
            HolidayProvider holidayProvider
    ) {
        return calculateDeadline(publicationDate, businessDays, holidayProvider, false);
    }

    /**
     * Computes a legal deadline with optional CPC Art. 220 judicial recess
     * suspension (December 20 through January 20 inclusive).
     */
    public static DeadlineResult calculateDeadline(
            LocalDate publicationDate,
            int businessDays,
            HolidayProvider holidayProvider,
            boolean suspendJudicialRecess
    ) {
        Objects.requireNonNull(publicationDate, "publicationDate must not be null");
        if (businessDays < 1) {
            throw new IllegalArgumentException("businessDays must be >= 1");
        }

        LocalDate cursor = publicationDate;
        int counted = 0;
        int skippedWeekends = 0;
        int skippedRecessDays = 0;
        List<SkippedHoliday> skippedHolidays = new ArrayList<>();

        while (counted < businessDays) {
            cursor = cursor.plusDays(1);
            if (suspendJudicialRecess && isJudicialRecess(cursor)) {
                skippedRecessDays++;
                continue;
            }
            if (isWeekend(cursor)) {
                skippedWeekends++;
                continue;
            }
            if (holidayProvider != null) {
                Optional<String> holidayName = holidayProvider.getHolidayName(cursor);
                if (holidayName.isPresent()) {
                    skippedHolidays.add(new SkippedHoliday(cursor, holidayName.get()));
                    continue;
                }
            }
            counted++;
        }

        return new DeadlineResult(
                publicationDate,
                cursor,
                businessDays,
                DateRange.of(publicationDate, cursor).totalDays(),
                skippedWeekends,
                skippedRecessDays,
                Collections.unmodifiableList(skippedHolidays)
        );
    }

    public record SkippedHoliday(LocalDate date, String name) {
    }

    public record DeadlineResult(
            LocalDate startDate,
            LocalDate dueDate,
            int businessDays,
            long calendarDays,
            int skippedWeekends,
            int skippedRecessDays,
            List<SkippedHoliday> skippedHolidays
    ) {
        public DateRange toDateRange() {
            return DateRange.of(startDate, dueDate);
        }
    }
}

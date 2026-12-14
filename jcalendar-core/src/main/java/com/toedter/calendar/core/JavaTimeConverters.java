/*
 * JCalendar Modern - Core java.time Compatibility Layer
 * Original JCalendar Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (2026) under GNU LGPL v2.1.
 */
package com.toedter.calendar.core;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.Objects;

/**
 * Bidirectional conversion utilities between legacy {@link Date}/{@link Calendar}
 * and the modern {@code java.time} API ({@link LocalDate}, {@link LocalDateTime},
 * {@link ZonedDateTime}, {@link Instant}).
 */
public final class JavaTimeConverters {

    public static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private JavaTimeConverters() {
    }

    public static LocalDate toLocalDate(Date date) {
        return toLocalDate(date, ZoneId.systemDefault());
    }

    public static LocalDate toLocalDate(Date date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return date.toInstant().atZone(zoneId).toLocalDate();
    }

    public static LocalDate toLocalDate(Calendar calendar) {
        if (calendar == null) {
            return null;
        }
        return LocalDate.of(
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH)
        );
    }

    public static Date toLegacyDate(LocalDate localDate) {
        return toLegacyDate(localDate, ZoneId.systemDefault());
    }

    public static Date toLegacyDate(LocalDate localDate, ZoneId zoneId) {
        if (localDate == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        // atStartOfDay(zoneId) safely handles DST spring-forward gaps.
        ZonedDateTime zdt = localDate.atStartOfDay(zoneId);
        return Date.from(zdt.toInstant());
    }

    public static Calendar toLegacyCalendar(LocalDate localDate, Locale locale) {
        if (localDate == null) {
            return null;
        }
        Locale effectiveLocale = locale != null ? locale : Locale.getDefault();
        Calendar cal = GregorianCalendar.getInstance(effectiveLocale);
        cal.clear();
        cal.set(localDate.getYear(), localDate.getMonthValue() - 1, localDate.getDayOfMonth(), 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    public static LocalDateTime toLocalDateTime(Date date) {
        return toLocalDateTime(date, ZoneId.systemDefault());
    }

    public static LocalDateTime toLocalDateTime(Date date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        return Instant.ofEpochMilli(date.getTime()).atZone(zoneId).toLocalDateTime();
    }

    public static Date toLegacyDate(LocalDateTime dateTime) {
        return toLegacyDate(dateTime, ZoneId.systemDefault());
    }

    public static Date toLegacyDate(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        ZonedDateTime zdt = dateTime.atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    public static LocalTime toLocalTime(Date date, ZoneId zoneId) {
        LocalDateTime ldt = toLocalDateTime(date, zoneId);
        return ldt != null ? ldt.toLocalTime() : null;
    }

    public static ZonedDateTime toZonedDateTime(Date date, ZoneId zoneId) {
        if (date == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        return Instant.ofEpochMilli(date.getTime()).atZone(zoneId);
    }

    public static Instant toInstant(LocalDateTime dateTime, ZoneId zoneId) {
        if (dateTime == null) {
            return null;
        }
        Objects.requireNonNull(zoneId, "zoneId must not be null");
        // Prefer earlier offset during DST fall-back overlap for deterministic conversion
        return dateTime.atZone(zoneId).withEarlierOffsetAtOverlap().toInstant();
    }
}

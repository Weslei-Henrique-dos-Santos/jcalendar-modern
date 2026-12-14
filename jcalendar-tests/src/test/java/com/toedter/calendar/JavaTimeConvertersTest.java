/*
 * JCalendar Modern - JavaTimeConverters DST, Leap Year & Null Safety Tests (JUnit 5)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.core.JavaTimeConverters;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JavaTimeConvertersTest {

    @ParameterizedTest
    @ValueSource(strings = {"2024-02-29", "2000-02-29", "2026-01-01", "2026-12-31"})
    void roundTripsLeapAndBoundaryDatesAcrossZones(String isoDate) {
        LocalDate expected = LocalDate.parse(isoDate);
        ZoneId zone = ZoneId.of("America/Sao_Paulo");
        Date legacy = JavaTimeConverters.toLegacyDate(expected, zone);
        assertEquals(expected, JavaTimeConverters.toLocalDate(legacy, zone));

        Calendar cal = JavaTimeConverters.toLegacyCalendar(expected, Locale.forLanguageTag("pt-BR"));
        assertEquals(expected, JavaTimeConverters.toLocalDate(cal));
    }

    @Test
    void handlesDstSpringForwardAndFallBackSafely() {
        ZoneId ny = ZoneId.of("America/New_York");
        LocalDate springForwardDay = LocalDate.of(2026, 3, 8);
        Date legacy = JavaTimeConverters.toLegacyDate(springForwardDay, ny);
        assertEquals(springForwardDay, JavaTimeConverters.toLocalDate(legacy, ny));

        // DST fall-back overlap hour: 2026-11-01 01:30 America/New_York
        LocalDateTime overlap = LocalDateTime.of(2026, 11, 1, 1, 30);
        Instant instant = JavaTimeConverters.toInstant(overlap, ny);
        ZonedDateTime zdt = JavaTimeConverters.toZonedDateTime(Date.from(instant), ny);
        assertEquals(overlap, zdt.toLocalDateTime());
    }

    @Test
    void handlesNullInputsGracefully() {
        assertNull(JavaTimeConverters.toLocalDate((Date) null));
        assertNull(JavaTimeConverters.toLocalDate((Calendar) null));
        assertNull(JavaTimeConverters.toLegacyDate((LocalDate) null));
        assertNull(JavaTimeConverters.toLegacyDate((LocalDateTime) null));
        assertNull(JavaTimeConverters.toZonedDateTime(null, ZoneId.of("UTC")));
        assertNull(JavaTimeConverters.toInstant(null, ZoneId.of("UTC")));
    }
}

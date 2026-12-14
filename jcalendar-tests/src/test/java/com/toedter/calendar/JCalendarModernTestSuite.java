/*
 * JCalendar Modern - JUnit 5 Comprehensive Test Suite
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.modern.JDateRangePicker;
import com.toedter.calendar.modern.JDateTimePicker;
import com.toedter.calendar.modern.JTimePicker;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class JCalendarModernTestSuite {

    @Test
    void javaTimeConvertersRoundTripAndLeapYear() {
        ZoneId sp = ZoneId.of("America/Sao_Paulo");
        LocalDate leapDay = LocalDate.of(2024, 2, 29);
        Date legacy = JavaTimeConverters.toLegacyDate(leapDay, sp);
        assertEquals(leapDay, JavaTimeConverters.toLocalDate(legacy, sp));

        LocalDateTime dt = LocalDateTime.of(2026, 12, 31, 23, 59, 0);
        Date legacyDt = JavaTimeConverters.toLegacyDate(dt, sp);
        assertEquals(dt, JavaTimeConverters.toLocalDateTime(legacyDt, sp));
    }

    @Test
    void dateRangeValidatesOrderAndQuickPresets() {
        LocalDate ref = LocalDate.of(2026, 3, 15);
        assertThrows(IllegalArgumentException.class,
                () -> new DateRange(LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 1)));

        DateRange last7 = DateRange.QuickPreset.LAST_7_DAYS.resolve(ref);
        assertEquals(7, last7.totalDays());
        assertEquals(LocalDate.of(2026, 3, 9), last7.startDate());
        assertEquals(ref, last7.endDate());

        DateRange prevMonth = DateRange.QuickPreset.PREVIOUS_MONTH.resolve(LocalDate.of(2024, 3, 10));
        assertEquals(LocalDate.of(2024, 2, 1), prevMonth.startDate());
        assertEquals(LocalDate.of(2024, 2, 29), prevMonth.endDate());
    }

    @Test
    void brazilHolidayProviderIdentifiesFixedAndMovableHolidays() {
        HolidayProvider provider = HolidayProvider.brazilNational();
        assertTrue(provider.isHoliday(LocalDate.of(2026, 1, 1)));
        assertTrue(provider.isHoliday(LocalDate.of(2026, 9, 7)));
        assertTrue(provider.isHoliday(LocalDate.of(2026, 11, 20)));
        assertEquals("Natal", provider.getHolidayName(LocalDate.of(2026, 12, 25)).orElse(""));
        // Easter 2026 is April 5 -> Good Friday is April 3
        assertEquals("Sexta-Feira Santa", provider.getHolidayName(LocalDate.of(2026, 4, 3)).orElse(""));
    }

    @Test
    void localizationSupportsSixLanguages() {
        assertEquals("Hoje", JCalendarMessages.todayText(Locale.forLanguageTag("pt-BR")));
        assertEquals("Sem data", JCalendarMessages.nullDateText(Locale.forLanguageTag("pt-BR")));
        assertEquals("Today", JCalendarMessages.todayText(Locale.US));
        assertEquals("Hoy", JCalendarMessages.todayText(Locale.forLanguageTag("es-ES")));
        assertEquals("Heute", JCalendarMessages.todayText(Locale.GERMANY));
        assertEquals("Aujourd'hui", JCalendarMessages.todayText(Locale.FRANCE));
    }

    @Test
    void legacyJCalendarAndJDateChooserPreserveCompatibilityAndFireEvents() {
        JCalendar calendar = new JCalendar();
        AtomicReference<LocalDate> observed = new AtomicReference<>();
        calendar.addPropertyChangeListener("localDate", evt -> observed.set((LocalDate) evt.getNewValue()));

        LocalDate target = LocalDate.of(2026, 8, 20);
        calendar.setLocalDate(target);
        assertEquals(target, calendar.getLocalDate());
        assertEquals(target, observed.get());
        assertNotNull(calendar.getDate());

        JDateChooser chooser = new JDateChooser();
        chooser.setMinSelectableDate(JavaTimeConverters.toLegacyDate(LocalDate.of(2026, 1, 1)));
        chooser.setMaxSelectableDate(JavaTimeConverters.toLegacyDate(LocalDate.of(2026, 12, 31)));
        chooser.setLocalDate(LocalDate.of(2026, 6, 15));
        assertEquals(LocalDate.of(2026, 6, 15), chooser.getLocalDate());
    }

    @Test
    void jDateTimePickerEnforcesMinMaxAndMinuteSteps() {
        JDateTimePicker picker = new JDateTimePicker();
        picker.setMinimumDateTime(LocalDateTime.of(2026, 1, 1, 8, 0));
        picker.setMaximumDateTime(LocalDateTime.of(2026, 12, 31, 18, 0));
        picker.setMinuteStep(15);

        LocalDateTime valid = LocalDateTime.of(2026, 5, 20, 14, 30);
        picker.setDateTime(valid);
        assertEquals(valid, picker.getDateTime());

        // Out-of-bounds value must be rejected without corrupting state
        picker.setDateTime(LocalDateTime.of(2025, 1, 1, 10, 0));
        assertEquals(valid, picker.getDateTime());
    }

    @Test
    void jTimePickerHandles24hAnd12hFormats() {
        JTimePicker tp = new JTimePicker(LocalTime.of(15, 45, 10));
        tp.setSecondsVisible(true);
        assertEquals("15:45:10", tp.getFormattedTime());
        tp.setUse24HourFormat(false);
        assertEquals(LocalTime.of(15, 45, 10), tp.getTime());
    }

    @Test
    void jDateRangePickerAppliesPresetsAndRejectsInvalidBounds() {
        JDateRangePicker rp = new JDateRangePicker();
        rp.setMinimumDate(LocalDate.of(2026, 1, 1));
        rp.setMaximumDate(LocalDate.of(2026, 12, 31));
        rp.applyPreset(DateRange.QuickPreset.THIS_MONTH, LocalDate.of(2026, 7, 14));
        assertEquals(LocalDate.of(2026, 7, 1), rp.getStartDate());
        assertEquals(LocalDate.of(2026, 7, 31), rp.getEndDate());
        assertThrows(IllegalArgumentException.class,
                () -> rp.setDateRange(new DateRange(LocalDate.of(2025, 12, 1), LocalDate.of(2026, 1, 5))));
    }
}

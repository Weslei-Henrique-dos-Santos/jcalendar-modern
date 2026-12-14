/*
 * JCalendar Modern - Swing Editors, Disabled Dates & Pickers Validation Tests (JUnit 5)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.DateRange.QuickPreset;
import com.toedter.calendar.modern.JDateRangePicker;
import com.toedter.calendar.modern.JDateTimePicker;
import com.toedter.calendar.modern.JTimePicker;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class SwingAndPickersValidationTest {

    @Test
    void jCalendarSupportsDisabledDatesWeekendsAndRangeHighlight() {
        JCalendar calendar = new JCalendar(LocalDate.of(2026, 5, 10), Locale.forLanguageTag("pt-BR"), true, true);
        LocalDate blocked = LocalDate.of(2026, 5, 15);
        calendar.setDisabledDates(List.of(blocked));
        calendar.setWeekendsDisabled(true);
        DateRange range = DateRange.of(LocalDate.of(2026, 5, 11), LocalDate.of(2026, 5, 20));
        calendar.setSelectedDateRange(range);

        assertTrue(calendar.getDayChooser().getDisabledDates().contains(blocked));
        assertTrue(calendar.getDayChooser().isWeekendsDisabled());
        assertEquals(range, calendar.getDayChooser().getSelectedDateRange());
    }

    @Test
    void jTimePickerEnforcesMinimumAndMaximumTimeBounds() {
        JTimePicker picker = new JTimePicker(LocalTime.of(10, 0));
        picker.setMinimumTime(LocalTime.of(8, 0));
        picker.setMaximumTime(LocalTime.of(18, 0));

        picker.setTime(LocalTime.of(14, 30));
        assertEquals(LocalTime.of(14, 30), picker.getTime());

        // Out-of-bounds times must be ignored without corrupting state
        picker.setTime(LocalTime.of(6, 0));
        assertEquals(LocalTime.of(14, 30), picker.getTime());

        picker.setTime(LocalTime.of(22, 0));
        assertEquals(LocalTime.of(14, 30), picker.getTime());
    }

    @Test
    void jDateRangePickerLocalizesQuickPresetLabelsInPtBrAndEn() {
        JDateRangePicker picker = new JDateRangePicker();
        picker.setLocale(Locale.forLanguageTag("pt-BR"));
        assertEquals("Últimos 15 dias", picker.resolvePresetLabel(QuickPreset.LAST_15_DAYS));
        assertEquals("Este mês", picker.resolvePresetLabel(QuickPreset.THIS_MONTH));

        picker.setLocale(Locale.US);
        assertEquals("Last 15 days", picker.resolvePresetLabel(QuickPreset.LAST_15_DAYS));
        assertEquals("This month", picker.resolvePresetLabel(QuickPreset.THIS_MONTH));
    }

    @Test
    void jDateTimePickerPropagatesDateBoundsToEmbeddedCalendar() {
        JDateTimePicker picker = new JDateTimePicker(LocalDateTime.of(2026, 6, 15, 10, 0));
        picker.setMinimumDateTime(LocalDateTime.of(2026, 6, 1, 8, 0));
        picker.setMaximumDateTime(LocalDateTime.of(2026, 6, 30, 18, 0));

        assertTrue(picker.isWithinBounds(LocalDateTime.of(2026, 6, 15, 10, 0)));
        assertFalse(picker.isWithinBounds(LocalDateTime.of(2026, 5, 31, 23, 59)));
        assertFalse(picker.isWithinBounds(LocalDateTime.of(2026, 7, 1, 0, 1)));
        assertEquals(LocalDate.of(2026, 6, 15), picker.getCalendar().getLocalDate());
    }

    @Test
    void jDateTimePickerFiresSingleEventAndSupportsCancelRollbackOnEdt() throws Exception {
        java.util.concurrent.atomic.AtomicInteger eventCount = new java.util.concurrent.atomic.AtomicInteger();
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            LocalDateTime initial = LocalDateTime.of(2026, 8, 10, 14, 30);
            JDateTimePicker picker = new JDateTimePicker(initial);
            picker.addPropertyChangeListener("dateTime", evt -> eventCount.incrementAndGet());

            picker.openPopup();
            LocalDateTime modified = LocalDateTime.of(2026, 8, 12, 16, 45);
            picker.setDateTime(modified);
            assertEquals(modified, picker.getDateTime());
            assertEquals(1, eventCount.get());

            picker.cancelPopupSelection();
            assertEquals(initial, picker.getDateTime());
            assertFalse(picker.isPopupVisible());

            picker.setEnabled(false);
            assertFalse(picker.isEnabled());
        });
    }

    @Test
    void jCalendarFiresSingleLocalDateEventAndEditorsPreserveLegacyApi() {
        java.util.concurrent.atomic.AtomicInteger count = new java.util.concurrent.atomic.AtomicInteger();
        JCalendar calendar = new JCalendar(LocalDate.of(2026, 3, 1), Locale.forLanguageTag("pt-BR"), true, true);
        calendar.addPropertyChangeListener("localDate", evt -> count.incrementAndGet());
        calendar.setLocalDate(LocalDate.of(2026, 3, 20));
        assertEquals(1, count.get());

        JTextFieldDateEditor textEditor = new JTextFieldDateEditor("dd/MM/yyyy", "##/##/####", '_');
        textEditor.setLocalDate(LocalDate.of(2026, 9, 7));
        assertEquals(LocalDate.of(2026, 9, 7), textEditor.getLocalDate());
        assertNotNull(textEditor.getDate());

        JSpinnerDateEditor spinnerEditor = new JSpinnerDateEditor();
        spinnerEditor.setLocalDate(LocalDate.of(2026, 10, 12));
        assertEquals(LocalDate.of(2026, 10, 12), spinnerEditor.getLocalDate());
    }
}

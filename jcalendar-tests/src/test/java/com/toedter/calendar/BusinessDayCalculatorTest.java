/*
 * JCalendar Modern - BusinessDayCalculator & CPC Art. 219 Deadline Tests (JUnit 5)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar;

import static org.junit.jupiter.api.Assertions.*;

import com.toedter.calendar.core.BusinessDayCalculator;
import com.toedter.calendar.core.BusinessDayCalculator.DeadlineResult;
import com.toedter.calendar.core.HolidayProvider;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BusinessDayCalculatorTest {

    private final HolidayProvider br = HolidayProvider.brazilNational();

    @Test
    void calculatesCpc15BusinessDaysSkippingGoodFridayAndWeekends() {
        // 2026-04-01 (Wednesday): April 3 is Good Friday (Sexta-Feira Santa), April 21 is Tiradentes
        DeadlineResult result = BusinessDayCalculator.calculateDeadline(LocalDate.of(2026, 4, 1), 15, br);
        assertEquals(15, result.businessDays());
        assertEquals(LocalDate.of(2026, 4, 24), result.dueDate());
        assertEquals(2, result.skippedHolidays().size());
        assertEquals("Sexta-Feira Santa", result.skippedHolidays().get(0).name());
        assertEquals("Tiradentes", result.skippedHolidays().get(1).name());
        assertTrue(result.skippedWeekends() >= 6);
    }

    @Test
    void nextOrSameBusinessDaySkipsWeekendAndHoliday() {
        // 2026-04-03 is Good Friday -> Apr 4 Sat -> Apr 5 Sun -> next business day is Apr 6 (Mon)
        assertEquals(LocalDate.of(2026, 4, 6),
                BusinessDayCalculator.nextOrSameBusinessDay(LocalDate.of(2026, 4, 3), br));
        // Already a business day
        assertEquals(LocalDate.of(2026, 4, 6),
                BusinessDayCalculator.nextOrSameBusinessDay(LocalDate.of(2026, 4, 6), br));
    }

    @ParameterizedTest
    @CsvSource({
        "2026-01-01, false",
        "2026-01-02, true",
        "2026-01-03, false",
        "2026-01-04, false",
        "2026-12-25, false"
    })
    void identifiesBusinessDaysCorrectly(String isoDate, boolean expected) {
        assertEquals(expected, BusinessDayCalculator.isBusinessDay(LocalDate.parse(isoDate), br));
    }

    @Test
    void rejectsNonPositiveBusinessDayCount() {
        assertThrows(IllegalArgumentException.class,
                () -> BusinessDayCalculator.calculateDeadline(LocalDate.of(2026, 5, 1), 0, br));
    }

    @Test
    void suspendsDeadlineAcrossCpcArt220JudicialRecess() {
        // Publication 2026-12-15 (Tue) + 10 business days with CPC Art. 220 recess (Dec 20 - Jan 20):
        // Dec 16, 17, 18 = 3 business days; Dec 19 = Sat (weekend); Dec 20..Jan 20 = 32 recess days;
        // Resumes Jan 21 (Thu), 22 (Fri), 25 (Mon), 26, 27, 28, 29 (Fri) = 7 remaining -> due 2027-01-29.
        DeadlineResult result = BusinessDayCalculator.calculateDeadline(LocalDate.of(2026, 12, 15), 10, br, true);
        assertEquals(32, result.skippedRecessDays());
        assertEquals(LocalDate.of(2027, 1, 29), result.dueDate());
    }

    @Test
    void supportsStateAndCompositeMunicipalHolidays() {
        HolidayProvider spWithCity = HolidayProvider.composite(
                HolidayProvider.brazilWithState("SP"),
                HolidayProvider.custom(java.util.Map.of(LocalDate.of(2026, 1, 25), "Aniversário de São Paulo"))
        );
        assertEquals("Revolução Constitucionalista (SP)",
                spWithCity.getHolidayName(LocalDate.of(2026, 7, 9)).orElse(""));
        assertEquals("Aniversário de São Paulo",
                spWithCity.getHolidayName(LocalDate.of(2026, 1, 25)).orElse(""));
    }
}

/*
 * JCalendar Modern - Holidays, Custom Events, and Validation Models
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.core;

import java.awt.Color;
import java.time.LocalDate;
import java.time.Month;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Contract for supplying holidays to calendars and business-day calculators.
 */
public interface HolidayProvider {

    Optional<String> getHolidayName(LocalDate date);

    default boolean isHoliday(LocalDate date) {
        return date != null && getHolidayName(date).isPresent();
    }

    /**
     * Built-in provider for Brazilian national holidays including movable
     * Easter-based dates (Carnaval, Sexta-Feira Santa, Corpus Christi).
     */
    static HolidayProvider brazilNational() {
        return new BrazilHolidayProvider();
    }

    /**
     * Combines Brazilian national holidays with fixed state holidays for major UFs
     * (SP, RJ, BA, RS, CE, PE, DF) for Shofet legal deadline computation.
     */
    static HolidayProvider brazilWithState(String uf) {
        if (uf == null || uf.isBlank()) {
            return brazilNational();
        }
        String code = uf.trim().toUpperCase(java.util.Locale.ROOT);
        HolidayProvider stateProvider = date -> {
            if (date == null) {
                return Optional.empty();
            }
            int m = date.getMonthValue();
            int d = date.getDayOfMonth();
            return switch (code) {
                case "SP" -> (m == 7 && d == 9) ? Optional.of("Revolução Constitucionalista (SP)") : Optional.empty();
                case "RJ" -> (m == 4 && d == 23) ? Optional.of("Dia de São Jorge (RJ)") : Optional.empty();
                case "BA" -> (m == 7 && d == 2) ? Optional.of("Independência da Bahia (BA)") : Optional.empty();
                case "RS" -> (m == 9 && d == 20) ? Optional.of("Revolução Farroupilha (RS)") : Optional.empty();
                case "CE" -> (m == 3 && d == 25) ? Optional.of("Data Magna do Ceará (CE)") : Optional.empty();
                case "PE" -> (m == 3 && d == 6) ? Optional.of("Data Magna de Pernambuco (PE)") : Optional.empty();
                case "DF" -> (m == 11 && d == 30) ? Optional.of("Dia do Evangélico (DF)") : Optional.empty();
                default -> Optional.empty();
            };
        };
        return composite(brazilNational(), stateProvider);
    }

    /**
     * Creates a provider from an explicit map of local/municipal holiday dates.
     */
    static HolidayProvider custom(Map<LocalDate, String> customHolidays) {
        Map<LocalDate, String> copy = customHolidays != null
                ? Collections.unmodifiableMap(new HashMap<>(customHolidays))
                : Collections.emptyMap();
        return date -> date == null ? Optional.empty() : Optional.ofNullable(copy.get(date));
    }

    /**
     * Composes multiple providers in priority order (first non-empty holiday wins).
     */
    static HolidayProvider composite(HolidayProvider... providers) {
        return date -> {
            if (date == null || providers == null) {
                return Optional.empty();
            }
            for (HolidayProvider provider : providers) {
                if (provider != null) {
                    Optional<String> match = provider.getHolidayName(date);
                    if (match.isPresent()) {
                        return match;
                    }
                }
            }
            return Optional.empty();
        };
    }

    final class BrazilHolidayProvider implements HolidayProvider {
        private final Map<Integer, Map<LocalDate, String>> cache = new HashMap<>();

        @Override
        public Optional<String> getHolidayName(LocalDate date) {
            if (date == null) {
                return Optional.empty();
            }
            Map<LocalDate, String> yearHolidays = cache.computeIfAbsent(date.getYear(), this::computeYear);
            return Optional.ofNullable(yearHolidays.get(date));
        }

        private Map<LocalDate, String> computeYear(int year) {
            Map<LocalDate, String> map = new HashMap<>();
            map.put(LocalDate.of(year, Month.JANUARY, 1), "Confraternização Universal");
            map.put(LocalDate.of(year, Month.APRIL, 21), "Tiradentes");
            map.put(LocalDate.of(year, Month.MAY, 1), "Dia do Trabalho");
            map.put(LocalDate.of(year, Month.SEPTEMBER, 7), "Independência do Brasil");
            map.put(LocalDate.of(year, Month.OCTOBER, 12), "Nossa Senhora Aparecida");
            map.put(LocalDate.of(year, Month.NOVEMBER, 2), "Finados");
            map.put(LocalDate.of(year, Month.NOVEMBER, 15), "Proclamação da República");
            map.put(LocalDate.of(year, Month.NOVEMBER, 20), "Dia da Consciência Negra");
            map.put(LocalDate.of(year, Month.DECEMBER, 25), "Natal");

            LocalDate easter = computeEasterSunday(year);
            map.put(easter.minusDays(47), "Carnaval");
            map.put(easter.minusDays(2), "Sexta-Feira Santa");
            map.put(easter.plusDays(60), "Corpus Christi");
            return Collections.unmodifiableMap(map);
        }

        /**
         * Anonymous Gregorian algorithm (Meeus/Jones/Butcher) for Easter Sunday.
         */
        public static LocalDate computeEasterSunday(int year) {
            int a = year % 19;
            int b = year / 100;
            int c = year % 100;
            int d = b / 4;
            int e = b % 4;
            int f = (b + 8) / 25;
            int g = (b - f + 1) / 3;
            int h = (19 * a + b - d - g + 15) % 30;
            int i = c / 4;
            int k = c % 4;
            int l = (32 + 2 * e + 2 * i - h - k) % 7;
            int m = (a + 11 * h + 22 * l) / 451;
            int month = (h + l - 7 * m + 114) / 31;
            int day = ((h + l - 7 * m + 114) % 31) + 1;
            return LocalDate.of(year, month, day);
        }
    }

    /**
     * Represents a visual appointment/deadline marker on a calendar date.
     */
    record CalendarEvent(LocalDate date, String title, String category, Color indicatorColor) {
        public CalendarEvent {
            if (date == null) {
                throw new IllegalArgumentException("Event date cannot be null");
            }
            if (title == null || title.isBlank()) {
                throw new IllegalArgumentException("Event title cannot be blank");
            }
            if (indicatorColor == null) {
                indicatorColor = new Color(0x2563EB);
            }
        }
    }
}

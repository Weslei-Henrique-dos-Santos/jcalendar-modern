/*
 * JCalendar Modern - UTF-8 ResourceBundle Localization Helper
 * Original JCalendar Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 */
package com.toedter.calendar.i18n;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Runtime localization accessor backed by UTF-8 {@link ResourceBundle} files
 * (native UTF-8 in Java 9+, replacing the legacy ISO-8859-1 workaround).
 */
public final class JCalendarMessages {

    public static final String BUNDLE_BASE_NAME = "com.toedter.calendar.i18n.jcalendar";

    public static final List<Locale> PRIMARY_LOCALES = List.of(
            Locale.forLanguageTag("pt-BR"),
            Locale.forLanguageTag("pt-PT"),
            Locale.forLanguageTag("en-US"),
            Locale.forLanguageTag("es-ES"),
            Locale.forLanguageTag("de-DE"),
            Locale.forLanguageTag("fr-FR")
    );

    private static final ResourceBundle.Control NO_FALLBACK_CONTROL =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private JCalendarMessages() {
    }

    public static ResourceBundle getBundle(Locale locale) {
        Locale target = locale != null ? locale : Locale.getDefault();
        return ResourceBundle.getBundle(BUNDLE_BASE_NAME, target, NO_FALLBACK_CONTROL);
    }

    public static String get(Locale locale, String key, String fallback) {
        try {
            return getBundle(locale).getString(key);
        } catch (MissingResourceException ex) {
            return fallback;
        }
    }

    public static String todayText(Locale locale) {
        return get(locale, "todayButton.text", "Today");
    }

    public static String nullDateText(Locale locale) {
        return get(locale, "nullDateButton.text", "No Date");
    }

    public static String nowText(Locale locale) {
        return get(locale, "nowButton.text", "Now");
    }

    public static String clearText(Locale locale) {
        return get(locale, "clearButton.text", "Clear");
    }

    public static String cancelText(Locale locale) {
        return get(locale, "cancelButton.text", "Cancel");
    }

    public static DateTimeFormatter defaultDateFormatter(Locale locale) {
        Locale target = locale != null ? locale : Locale.getDefault();
        if ("pt".equals(target.getLanguage()) || "es".equals(target.getLanguage()) || "fr".equals(target.getLanguage())) {
            return DateTimeFormatter.ofPattern("dd/MM/yyyy", target);
        }
        if ("de".equals(target.getLanguage())) {
            return DateTimeFormatter.ofPattern("dd.MM.yyyy", target);
        }
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(target);
    }
}

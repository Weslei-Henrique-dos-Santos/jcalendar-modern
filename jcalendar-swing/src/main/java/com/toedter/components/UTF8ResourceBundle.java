/*
 * Original Copyright (C) 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (native UTF-8 ResourceBundle since JDK 9+).
 */
package com.toedter.components;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Preserved compatibility facade over {@link ResourceBundle}.
 * Since Java 9+, standard {@code ResourceBundle.getBundle} natively reads UTF-8
 * {@code .properties} files without custom {@code PropertyResourceBundle} re-encoding.
 */
public final class UTF8ResourceBundle {

    private UTF8ResourceBundle() {
    }

    public static ResourceBundle getBundle(String baseName, Locale locale) {
        return ResourceBundle.getBundle(baseName, locale != null ? locale : Locale.getDefault());
    }
}

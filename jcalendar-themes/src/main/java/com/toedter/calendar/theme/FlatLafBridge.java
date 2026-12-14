/*
 * JCalendar Modern - Optional FlatLaf Integration Bridge
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.theme;

import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.LookAndFeel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Reflection-safe optional bridge for FlatLaf so applications can use
 * JCalendar Modern with or without FlatLaf on the runtime classpath.
 */
public final class FlatLafBridge {

    private static final String FLAT_LIGHT_LAF = "com.formdev.flatlaf.FlatLightLaf";
    private static final String FLAT_DARK_LAF = "com.formdev.flatlaf.FlatDarkLaf";

    private FlatLafBridge() {
    }

    public static boolean isFlatLafAvailable() {
        try {
            Class.forName(FLAT_LIGHT_LAF);
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    public static boolean isFlatLafActive() {
        LookAndFeel laf = UIManager.getLookAndFeel();
        return laf != null && laf.getClass().getName().startsWith("com.formdev.flatlaf.");
    }

    public static boolean installLight() {
        return installByClassName(FLAT_LIGHT_LAF);
    }

    public static boolean installDark() {
        return installByClassName(FLAT_DARK_LAF);
    }

    public static boolean installSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            refreshAllWindows();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void applyFlatClientProperties(JComponent component, int arc) {
        if (component == null) {
            return;
        }
        component.putClientProperty("JComponent.roundRect", Boolean.TRUE);
        component.putClientProperty("FlatLaf.style", "arc: " + Math.max(0, arc));
    }

    private static boolean installByClassName(String className) {
        try {
            Class<?> lafClass = Class.forName(className);
            LookAndFeel laf = (LookAndFeel) lafClass.getDeclaredConstructor().newInstance();
            UIManager.setLookAndFeel(laf);
            refreshAllWindows();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void refreshAllWindows() {
        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
        }
    }
}

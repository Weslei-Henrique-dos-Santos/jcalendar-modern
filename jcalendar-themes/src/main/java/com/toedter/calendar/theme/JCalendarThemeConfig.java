/*
 * JCalendar Modern - Theme Configuration
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/**
 * Immutable theme configuration supporting light, dark, Look-and-Feel adaptive,
 * and custom corporate palettes with HiDPI scaling.
 */
public record JCalendarThemeConfig(
        boolean dark,
        Color surfaceBackground,
        Color headerBackground,
        Color borderColor,
        Color primaryForeground,
        Color mutedForeground,
        Color weekdayForeground,
        Color sundayForeground,
        Color accentColor,
        Color accentForeground,
        Color hoverBackground,
        Color rangeHighlightBackground,
        Color holidayForeground,
        Color holidayBackground,
        Color invalidForeground,
        int cornerRadius,
        float uiScale,
        Font baseFont
) {
    public static JCalendarThemeConfig light() {
        return new JCalendarThemeConfig(
                false,
                Color.WHITE,
                new Color(0xF1F5F9),
                new Color(0xCBD5E1),
                new Color(0x0F172A),
                new Color(0x64748B),
                new Color(0x0F766E),
                new Color(0xB91C1C),
                new Color(0x2563EB),
                Color.WHITE,
                new Color(0xEFF6FF),
                new Color(0xDBEAFE),
                new Color(0x15803D),
                new Color(0xDCFCE7),
                new Color(0xDC2626),
                8,
                1.0f,
                resolveDefaultFont()
        );
    }

    public static JCalendarThemeConfig darkTheme() {
        return new JCalendarThemeConfig(
                true,
                new Color(0x1E293B),
                new Color(0x0F172A),
                new Color(0x334155),
                new Color(0xF8FAFC),
                new Color(0x94A3B8),
                new Color(0x5EEAD4),
                new Color(0xFCA5A5),
                new Color(0x3B82F6),
                Color.WHITE,
                new Color(0x1E3A8A),
                new Color(0x1D4ED8),
                new Color(0x86EFAC),
                new Color(0x14532D),
                new Color(0xF87171),
                8,
                1.0f,
                resolveDefaultFont()
        );
    }

    public static JCalendarThemeConfig fromActiveLookAndFeel() {
        Color panelBg = UIManager.getColor("Panel.background");
        if (panelBg != null) {
            double luminance = (0.299 * panelBg.getRed() + 0.587 * panelBg.getGreen() + 0.114 * panelBg.getBlue()) / 255.0;
            return luminance < 0.5 ? darkTheme() : light();
        }
        return light();
    }

    public Font scaledFont(int style, float sizeOffset) {
        Font f = baseFont != null ? baseFont : resolveDefaultFont();
        float scaledSize = Math.max(10f, (f.getSize2D() + sizeOffset) * uiScale);
        return f.deriveFont(style, scaledSize);
    }

    private static Font resolveDefaultFont() {
        Font uiFont = UIManager.getFont("Label.font");
        return uiFont != null ? uiFont : new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    }
}

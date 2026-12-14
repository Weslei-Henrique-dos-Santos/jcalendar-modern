/*
 * Original Copyright (C) 2004 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 compatibility in JCalendar Modern.
 */
package com.toedter.plaf;

import java.awt.Font;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;

/**
 * Preserved legacy Metal Look-and-Feel theme class for backward compatibility.
 * New applications should prefer {@link com.toedter.calendar.theme.JCalendarThemeConfig}
 * and {@link com.toedter.calendar.theme.FlatLafBridge}.
 */
public class JCalendarTheme extends DefaultMetalTheme {

    static final ColorUIResource PRIMARY1 = new ColorUIResource(37, 99, 235);
    static final ColorUIResource PRIMARY2 = new ColorUIResource(147, 197, 253);
    static final ColorUIResource PRIMARY3 = new ColorUIResource(219, 234, 254);
    static final ColorUIResource SECONDARY1 = new ColorUIResource(148, 163, 184);
    static final ColorUIResource SECONDARY2 = new ColorUIResource(203, 213, 225);
    static final ColorUIResource SECONDARY3 = new ColorUIResource(248, 250, 252);
    static final FontUIResource STANDARD_FONT = new FontUIResource(Font.SANS_SERIF, Font.PLAIN, 12);

    @Override
    public String getName() {
        return "JCalendar Modern Metal";
    }

    @Override
    protected ColorUIResource getPrimary1() {
        return PRIMARY1;
    }

    @Override
    protected ColorUIResource getPrimary2() {
        return PRIMARY2;
    }

    @Override
    protected ColorUIResource getPrimary3() {
        return PRIMARY3;
    }

    @Override
    protected ColorUIResource getSecondary1() {
        return SECONDARY1;
    }

    @Override
    protected ColorUIResource getSecondary2() {
        return SECONDARY2;
    }

    @Override
    protected ColorUIResource getSecondary3() {
        return SECONDARY3;
    }

    @Override
    public FontUIResource getControlTextFont() {
        return STANDARD_FONT;
    }

    @Override
    public FontUIResource getSystemTextFont() {
        return STANDARD_FONT;
    }

    @Override
    public FontUIResource getUserTextFont() {
        return STANDARD_FONT;
    }
}

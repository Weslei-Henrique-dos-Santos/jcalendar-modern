/*
 * Original Copyright (C) 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 in JCalendar Modern.
 */
package com.toedter.calendar;

import java.awt.Color;
import java.util.Date;

/**
 * Date evaluator contract preserved from JCalendar 1.4.
 * Note: Method spelling {@code getSpecialBackroundColor} and {@code getInvalidBackroundColor}
 * is intentionally preserved for strict binary/source compatibility with JCalendar 1.4.
 */
public interface IDateEvaluator {

    boolean isSpecial(Date date);

    Color getSpecialForegroundColor();

    Color getSpecialBackroundColor();

    String getSpecialTooltip();

    boolean isInvalid(Date date);

    Color getInvalidForegroundColor();

    Color getInvalidBackroundColor();

    String getInvalidTooltip();
}

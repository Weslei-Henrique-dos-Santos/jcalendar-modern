/*
 * Original Copyright (C) 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 in JCalendar Modern.
 */
package com.toedter.calendar;

import java.awt.Color;
import java.util.Date;

public class MinMaxDateEvaluator implements IDateEvaluator {

    private final DateUtil dateUtil = new DateUtil();

    @Override
    public boolean isSpecial(Date date) {
        return false;
    }

    @Override
    public Color getSpecialForegroundColor() {
        return null;
    }

    @Override
    public Color getSpecialBackroundColor() {
        return null;
    }

    @Override
    public String getSpecialTooltip() {
        return null;
    }

    @Override
    public boolean isInvalid(Date date) {
        return !dateUtil.checkDate(date);
    }

    @Override
    public Color getInvalidForegroundColor() {
        return null;
    }

    @Override
    public Color getInvalidBackroundColor() {
        return null;
    }

    @Override
    public String getInvalidTooltip() {
        return null;
    }

    public Date setMaxSelectableDate(Date max) {
        return dateUtil.setMaxSelectableDate(max);
    }

    public Date setMinSelectableDate(Date min) {
        return dateUtil.setMinSelectableDate(min);
    }

    public Date getMaxSelectableDate() {
        return dateUtil.getMaxSelectableDate();
    }

    public Date getMinSelectableDate() {
        return dateUtil.getMinSelectableDate();
    }
}

/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (java.time.Year, removed deprecated new Integer).
 */
package com.toedter.calendar;

import com.toedter.components.JSpinField;
import java.time.Year;

public class JYearChooser extends JSpinField {

    private static final long serialVersionUID = 2648810220491090064L;

    protected JDayChooser dayChooser;
    protected int startYear;
    protected int endYear;

    public JYearChooser() {
        super(1, 9999);
        setName("JYearChooser");
        this.startYear = 1900;
        this.endYear = 2100;
        setMinimum(startYear);
        setMaximum(endYear);
        setYear(Year.now().getValue());
    }

    public void setYear(int y) {
        int oldYear = getValue();
        super.setValue(y);
        int current = getValue();
        if (dayChooser != null) {
            dayChooser.setYear(current);
        }
        if (oldYear != current) {
            firePropertyChange("year", oldYear, current);
        }
    }

    @Override
    public void setValue(int value) {
        setYear(value);
    }

    public int getYear() {
        return getValue();
    }

    public void setDayChooser(JDayChooser dayChooser) {
        this.dayChooser = dayChooser;
    }

    public int getEndYear() {
        return endYear;
    }

    public void setEndYear(int endYear) {
        this.endYear = endYear;
        setMaximum(endYear);
    }

    public int getStartYear() {
        return startYear;
    }

    public void setStartYear(int startYear) {
        this.startYear = startYear;
        setMinimum(startYear);
    }
}

/*
 * Original Copyright (C) 2006 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 in JCalendar Modern with JCalendar 1.4 & OpenSwing compatibility.
 */
package com.toedter.calendar;

import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.Date;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class JSpinnerDateEditor extends JSpinner implements IDateEditor, FocusListener, ChangeListener {

    private static final long serialVersionUID = 5692204052306085316L;

    private final DateUtil dateUtil = new DateUtil();
    private Date date;
    private String dateFormatString = "dd/MM/yyyy";
    private Locale locale = Locale.getDefault();
    private boolean updating;

    public JSpinnerDateEditor() {
        super(new SpinnerDateModel());
        setName("JSpinnerDateEditor");
        setEditor(new JSpinner.DateEditor(this, dateFormatString));
        FlatLafBridge.applyFlatClientProperties(this, 6);
        addChangeListener(this);
        addFocusListener(this);
    }

    @Override
    public void stateChanged(ChangeEvent e) {
        if (!updating && getValue() instanceof Date next) {
            if (dateUtil.checkDate(next)) {
                setDate(next, false);
            }
        }
    }

    @Override
    public void focusGained(FocusEvent e) {
    }

    @Override
    public void focusLost(FocusEvent focusEvent) {
        if (getValue() instanceof Date next && dateUtil.checkDate(next)) {
            setDate(next, false);
        }
    }

    @Override
    public Date getDate() {
        return date;
    }

    @Override
    public void setDate(Date date) {
        setDate(date, true);
    }

    public void setDate(Date date, boolean updateModel) {
        if (date != null && !dateUtil.checkDate(date)) {
            return;
        }
        Date old = this.date;
        this.date = date;
        if (date != null && updateModel) {
            updating = true;
            try {
                setValue(date);
            } finally {
                updating = false;
            }
        }
        firePropertyChange("date", old, date);
    }

    @Override
    public void setDateFormatString(String dateFormatString) {
        if (dateFormatString != null && !dateFormatString.isBlank()) {
            this.dateFormatString = dateFormatString;
            setEditor(new JSpinner.DateEditor(this, dateFormatString));
        }
    }

    @Override
    public String getDateFormatString() {
        return dateFormatString;
    }

    @Override
    public void setSelectableDateRange(Date min, Date max) {
        dateUtil.setSelectableDateRange(min, max);
    }

    @Override
    public Date getMaxSelectableDate() {
        return dateUtil.getMaxSelectableDate();
    }

    @Override
    public Date getMinSelectableDate() {
        return dateUtil.getMinSelectableDate();
    }

    @Override
    public void setMaxSelectableDate(Date max) {
        dateUtil.setMaxSelectableDate(max);
    }

    @Override
    public void setMinSelectableDate(Date min) {
        dateUtil.setMinSelectableDate(min);
    }

    @Override
    public JComponent getUiComponent() {
        return this;
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }

    @Override
    public void setLocale(Locale locale) {
        if (locale != null) {
            this.locale = locale;
            super.setLocale(locale);
        }
    }
}

/*
 * Original Copyright (C) 2006 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 in JCalendar Modern.
 */
package com.toedter.calendar;

import com.toedter.calendar.core.JavaTimeConverters;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.util.Date;
import java.util.Locale;
import javax.swing.JComponent;

public interface IDateEditor {

    Date getDate();

    void setDate(Date date);

    default LocalDate getLocalDate() {
        return JavaTimeConverters.toLocalDate(getDate());
    }

    default void setLocalDate(LocalDate localDate) {
        setDate(JavaTimeConverters.toLegacyDate(localDate));
    }

    void setDateFormatString(String dateFormatString);

    String getDateFormatString();

    void setSelectableDateRange(Date min, Date max);

    Date getMaxSelectableDate();

    Date getMinSelectableDate();

    void setMaxSelectableDate(Date max);

    void setMinSelectableDate(Date min);

    JComponent getUiComponent();

    void setLocale(Locale locale);

    void setEnabled(boolean enabled);

    void addPropertyChangeListener(PropertyChangeListener listener);

    void addPropertyChangeListener(String propertyName, PropertyChangeListener listener);

    void removePropertyChangeListener(PropertyChangeListener listener);

    void removePropertyChangeListener(String propertyName, PropertyChangeListener listener);
}

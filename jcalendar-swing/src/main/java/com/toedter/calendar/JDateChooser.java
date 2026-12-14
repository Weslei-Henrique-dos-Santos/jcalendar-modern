/*
 * Original Copyright (C) 2004 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (java.time.LocalDate, HiDPI vector icon, FlatLaf client properties)
 * with strict binary compatibility for JCalendar 1.4 and OpenSwing DateControl.
 */
package com.toedter.calendar;

import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.theme.FlatLafBridge;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import com.toedter.calendar.theme.VectorIcons;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.beans.Beans;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

public class JDateChooser extends JPanel implements ActionListener, PropertyChangeListener {

    private static final long serialVersionUID = -4306412745720670722L;

    protected IDateEditor dateEditor;
    protected JButton calendarButton;
    protected JCalendar jcalendar;
    protected JPopupMenu popup;
    protected boolean isInitialized;
    protected boolean dateSelected;
    protected Date lastSelectedDate;

    private boolean updating;

    public JDateChooser() {
        this(null, null, null, null);
    }

    /**
     * Creates a new {@code JDateChooser} with the given {@link IDateEditor}.
     * Binary descriptor: {@code (Lcom/toedter/calendar/IDateEditor;)V}
     * (required by OpenSwing {@code DateControl} and legacy JCalendar 1.4 consumers).
     */
    public JDateChooser(IDateEditor dateEditor) {
        this(null, null, null, dateEditor);
    }

    public JDateChooser(Date date) {
        this(date, null);
    }

    public JDateChooser(Date date, String dateFormatString) {
        this(date, dateFormatString, null);
    }

    public JDateChooser(Date date, String dateFormatString, IDateEditor dateEditor) {
        this(null, date, dateFormatString, dateEditor);
    }

    public JDateChooser(LocalDate localDate) {
        this(null, JavaTimeConverters.toLegacyDate(localDate), null, null);
    }

    public JDateChooser(String datePattern, String maskPattern, char placeholder) {
        this(null, null, datePattern, new JTextFieldDateEditor(datePattern, maskPattern, placeholder));
    }

    public JDateChooser(JCalendar jcal, Date date, String dateFormatString, IDateEditor dateEditor) {
        super(new BorderLayout(4, 0));
        setName("JDateChooser");

        this.dateEditor = dateEditor != null ? dateEditor : new JTextFieldDateEditor();
        this.jcalendar = jcal != null ? jcal : new JCalendar(date);
        if (jcal != null && date != null) {
            this.jcalendar.setDate(date);
        }
        this.jcalendar.getDayChooser().setAlwaysFireDayProperty(true);

        if (dateFormatString != null && !dateFormatString.isBlank()) {
            this.dateEditor.setDateFormatString(dateFormatString);
        }

        this.popup = new JPopupMenu();
        this.popup.setLightWeightPopupEnabled(true);
        this.popup.add(this.jcalendar);

        this.calendarButton = new JButton(VectorIcons.calendarIcon(16, null)) {
            private static final long serialVersionUID = -1913767779079949668L;

            @Override
            public boolean isFocusable() {
                return false;
            }
        };
        this.calendarButton.setMargin(new Insets(2, 6, 2, 6));
        this.calendarButton.setPreferredSize(new Dimension(32, 28));
        this.calendarButton.setFocusPainted(false);
        this.calendarButton.setMnemonic(KeyEvent.VK_C);
        this.calendarButton.getAccessibleContext().setAccessibleName("Abrir calendário");
        FlatLafBridge.applyFlatClientProperties(this.calendarButton, 6);
        this.calendarButton.addActionListener(this);

        this.dateEditor.addPropertyChangeListener("date", this);
        this.jcalendar.addPropertyChangeListener("localDate", this);

        add(this.dateEditor.getUiComponent(), BorderLayout.CENTER);
        add(this.calendarButton, BorderLayout.EAST);

        this.isInitialized = true;
        if (date != null) {
            setDate(date);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!isEnabled() || Beans.isDesignTime()) {
            return;
        }
        if (popup.isVisible()) {
            popup.setVisible(false);
        } else {
            Date current = dateEditor.getDate();
            if (current != null) {
                updating = true;
                try {
                    jcalendar.setDate(current);
                } finally {
                    updating = false;
                }
            }
            popup.show(this, 0, getHeight() + 2);
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (updating) {
            return;
        }
        if ("date".equals(evt.getPropertyName()) && evt.getSource() == dateEditor) {
            Date oldDate = (Date) evt.getOldValue();
            Date nextDate = (Date) evt.getNewValue();
            this.lastSelectedDate = nextDate;
            this.dateSelected = nextDate != null;
            updating = true;
            try {
                if (nextDate != null) {
                    jcalendar.setDate(nextDate);
                }
            } finally {
                updating = false;
            }
            firePropertyChange("date", oldDate, nextDate);
            firePropertyChange("localDate",
                    JavaTimeConverters.toLocalDate(oldDate),
                    JavaTimeConverters.toLocalDate(nextDate));
        } else if ("localDate".equals(evt.getPropertyName()) && evt.getSource() == jcalendar) {
            LocalDate oldLocal = dateEditor.getLocalDate();
            LocalDate nextLocal = (LocalDate) evt.getNewValue();
            Date oldDate = JavaTimeConverters.toLegacyDate(oldLocal);
            Date nextDate = JavaTimeConverters.toLegacyDate(nextLocal);
            this.lastSelectedDate = nextDate;
            this.dateSelected = nextDate != null;
            updating = true;
            try {
                dateEditor.setDate(nextDate);
                popup.setVisible(false);
            } finally {
                updating = false;
            }
            if (!Objects.equals(oldLocal, nextLocal)) {
                firePropertyChange("date", oldDate, nextDate);
                firePropertyChange("localDate", oldLocal, nextLocal);
            }
        }
    }

    public Date getDate() {
        return dateEditor.getDate();
    }

    public void setDate(Date date) {
        Date oldDate = dateEditor.getDate();
        this.lastSelectedDate = date;
        this.dateSelected = date != null;
        updating = true;
        try {
            dateEditor.setDate(date);
            if (date != null) {
                jcalendar.setDate(date);
            }
        } finally {
            updating = false;
        }
        if (!Objects.equals(oldDate, date)) {
            firePropertyChange("date", oldDate, date);
            firePropertyChange("localDate",
                    JavaTimeConverters.toLocalDate(oldDate),
                    JavaTimeConverters.toLocalDate(date));
        }
    }

    public LocalDate getLocalDate() {
        return dateEditor.getLocalDate();
    }

    public void setLocalDate(LocalDate localDate) {
        setDate(JavaTimeConverters.toLegacyDate(localDate));
    }

    public Calendar getCalendar() {
        Date current = getDate();
        return current != null
                ? JavaTimeConverters.toLegacyCalendar(JavaTimeConverters.toLocalDate(current), getLocale())
                : null;
    }

    public void setCalendar(Calendar calendar) {
        setLocalDate(JavaTimeConverters.toLocalDate(calendar));
    }

    public JCalendar getJCalendar() {
        return jcalendar;
    }

    public JButton getCalendarButton() {
        return calendarButton;
    }

    public IDateEditor getDateEditor() {
        return dateEditor;
    }

    public String getDateFormatString() {
        return dateEditor.getDateFormatString();
    }

    public void setDateFormatString(String dfString) {
        dateEditor.setDateFormatString(dfString);
        invalidate();
    }

    /**
     * Preserved exact JCalendar 1.4 binary signature {@code setIcon(Ljavax/swing/ImageIcon;)V}.
     */
    public void setIcon(ImageIcon icon) {
        setIcon((Icon) icon);
    }

    public void setIcon(Icon icon) {
        if (icon != null && calendarButton != null) {
            calendarButton.setIcon(icon);
            invalidate();
        }
    }

    public void setThemeConfig(JCalendarThemeConfig theme) {
        if (jcalendar != null) {
            jcalendar.setThemeConfig(theme);
        }
    }

    public void setHolidayProvider(HolidayProvider provider) {
        if (jcalendar != null) {
            jcalendar.setHolidayProvider(provider);
        }
    }

    public void setSelectableDateRange(Date min, Date max) {
        jcalendar.setSelectableDateRange(min, max);
        dateEditor.setSelectableDateRange(min, max);
    }

    public Date getMinSelectableDate() {
        return jcalendar.getMinSelectableDate();
    }

    public void setMinSelectableDate(Date min) {
        jcalendar.setMinSelectableDate(min);
        dateEditor.setMinSelectableDate(min);
    }

    public Date getMaxSelectableDate() {
        return jcalendar.getMaxSelectableDate();
    }

    public void setMaxSelectableDate(Date max) {
        jcalendar.setMaxSelectableDate(max);
        dateEditor.setMaxSelectableDate(max);
    }

    public void cleanup() {
        if (dateEditor != null) {
            dateEditor.removePropertyChangeListener("date", this);
        }
        if (jcalendar != null) {
            jcalendar.removePropertyChangeListener("localDate", this);
        }
        if (calendarButton != null) {
            calendarButton.removeActionListener(this);
        }
    }

    @Override
    public boolean requestFocusInWindow() {
        if (dateEditor != null && dateEditor.getUiComponent() != null) {
            return dateEditor.getUiComponent().requestFocusInWindow();
        }
        return super.requestFocusInWindow();
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (isInitialized) {
            if (dateEditor != null && dateEditor.getUiComponent() != null) {
                dateEditor.getUiComponent().setFont(font);
            }
            if (jcalendar != null) {
                jcalendar.setFont(font);
            }
        }
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (isInitialized) {
            if (jcalendar != null) {
                SwingUtilities.updateComponentTreeUI(jcalendar);
            }
            if (popup != null) {
                SwingUtilities.updateComponentTreeUI(popup);
            }
        }
    }

    @Override
    public void setLocale(Locale l) {
        super.setLocale(l);
        if (dateEditor != null) {
            dateEditor.setLocale(l);
        }
        if (jcalendar != null) {
            jcalendar.setLocale(l);
        }
    }

    @Override
    public boolean isEnabled() {
        return super.isEnabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (dateEditor != null) {
            dateEditor.setEnabled(enabled);
        }
        if (calendarButton != null) {
            calendarButton.setEnabled(enabled);
        }
        if (jcalendar != null) {
            jcalendar.setEnabled(enabled);
        }
        if (!enabled && popup != null && popup.isVisible()) {
            popup.setVisible(false);
        }
    }
}

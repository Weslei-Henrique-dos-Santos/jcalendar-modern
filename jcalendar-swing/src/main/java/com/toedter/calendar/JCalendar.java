/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (java.time.LocalDate, HolidayProvider, CalendarEvent, themes, ResourceBundle i18n).
 */
package com.toedter.calendar;

import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.core.HolidayProvider.CalendarEvent;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import com.toedter.calendar.theme.VectorIcons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class JCalendar extends JPanel implements PropertyChangeListener {

    private static final long serialVersionUID = 8913369762644440133L;

    protected final JDayChooser dayChooser;
    protected final JMonthChooser monthChooser;
    protected final JYearChooser yearChooser;

    private final JPanel footerPanel;
    private final JButton prevMonthButton;
    private final JButton nextMonthButton;
    private final JButton todayButton;
    private final JButton nullDateButton;

    private Locale locale;
    private LocalDate localDate;
    private boolean todayButtonVisible;
    private boolean nullDateButtonVisible;
    private String todayButtonText;
    private String nullDateButtonText;
    private boolean updating;

    public JCalendar() {
        this((LocalDate) null, null, true, true);
    }

    public JCalendar(Date date) {
        this(date, null, true, true);
    }

    public JCalendar(Calendar calendar) {
        this(JavaTimeConverters.toLocalDate(calendar), null, true, true);
    }

    public JCalendar(Locale locale) {
        this((LocalDate) null, locale, true, true);
    }

    public JCalendar(Date date, Locale locale) {
        this(date, locale, true, true);
    }

    public JCalendar(Date date, boolean monthSpinner) {
        this(date, null, monthSpinner, true);
    }

    public JCalendar(Locale locale, boolean monthSpinner) {
        this((LocalDate) null, locale, monthSpinner, true);
    }

    public JCalendar(boolean monthSpinner) {
        this((LocalDate) null, null, monthSpinner, true);
    }

    public JCalendar(Date date, Locale locale, boolean monthSpinner, boolean weekOfYearVisible) {
        this(JavaTimeConverters.toLocalDate(date), locale, monthSpinner, weekOfYearVisible);
    }

    public JCalendar(LocalDate initialDate, Locale locale, boolean monthSpinner, boolean weekOfYearVisible) {
        super(new BorderLayout(0, 6));
        setName("JCalendar");
        this.locale = locale != null ? locale : Locale.getDefault();
        this.localDate = initialDate != null ? initialDate : LocalDate.now();

        this.dayChooser = new JDayChooser(weekOfYearVisible);
        this.monthChooser = new JMonthChooser(monthSpinner);
        this.yearChooser = new JYearChooser();

        monthChooser.setDayChooser(dayChooser);
        monthChooser.setYearChooser(yearChooser);
        yearChooser.setDayChooser(dayChooser);

        dayChooser.addPropertyChangeListener(this);
        monthChooser.addPropertyChangeListener(this);
        yearChooser.addPropertyChangeListener(this);

        this.prevMonthButton = new JButton(VectorIcons.chevronLeftIcon(14, null));
        this.prevMonthButton.setMargin(new Insets(2, 4, 2, 4));
        this.prevMonthButton.setPreferredSize(new Dimension(26, 26));
        this.prevMonthButton.setFocusPainted(false);
        this.prevMonthButton.getAccessibleContext().setAccessibleName("Mês anterior");
        this.prevMonthButton.addActionListener(e -> {
            LocalDate base = this.localDate != null ? this.localDate : LocalDate.now();
            setLocalDate(base.minusMonths(1));
        });

        this.nextMonthButton = new JButton(VectorIcons.chevronRightIcon(14, null));
        this.nextMonthButton.setMargin(new Insets(2, 4, 2, 4));
        this.nextMonthButton.setPreferredSize(new Dimension(26, 26));
        this.nextMonthButton.setFocusPainted(false);
        this.nextMonthButton.getAccessibleContext().setAccessibleName("Próximo mês");
        this.nextMonthButton.addActionListener(e -> {
            LocalDate base = this.localDate != null ? this.localDate : LocalDate.now();
            setLocalDate(base.plusMonths(1));
        });

        JPanel centerHeader = new JPanel(new BorderLayout(4, 0));
        centerHeader.setOpaque(false);
        centerHeader.add(monthChooser, BorderLayout.CENTER);
        centerHeader.add(yearChooser, BorderLayout.EAST);

        JPanel headerPanel = new JPanel(new BorderLayout(4, 0));
        headerPanel.setOpaque(false);
        headerPanel.add(prevMonthButton, BorderLayout.WEST);
        headerPanel.add(centerHeader, BorderLayout.CENTER);
        headerPanel.add(nextMonthButton, BorderLayout.EAST);

        this.todayButton = new JButton();
        this.todayButton.addActionListener(e -> setLocalDate(LocalDate.now()));

        this.nullDateButton = new JButton();
        this.nullDateButton.addActionListener(e -> setLocalDate(null));

        this.footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        this.footerPanel.setOpaque(false);
        this.footerPanel.add(todayButton);
        this.footerPanel.add(nullDateButton);
        this.footerPanel.setVisible(false);

        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(headerPanel, BorderLayout.NORTH);
        add(dayChooser, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        setLocale(this.locale);
        setLocalDate(this.localDate);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (updating) {
            return;
        }
        if ("localDate".equals(evt.getPropertyName()) && evt.getNewValue() instanceof LocalDate next) {
            LocalDate old = this.localDate;
            this.localDate = next;
            updating = true;
            try {
                monthChooser.setMonth(next.getMonthValue() - 1);
                yearChooser.setYear(next.getYear());
            } finally {
                updating = false;
            }
            firePropertyChange("calendar", JavaTimeConverters.toLegacyCalendar(old, locale),
                    JavaTimeConverters.toLegacyCalendar(next, locale));
            firePropertyChange("date", JavaTimeConverters.toLegacyDate(old),
                    JavaTimeConverters.toLegacyDate(next));
            firePropertyChange("localDate", old, next);
        }
    }

    public LocalDate getLocalDate() {
        return localDate;
    }

    public void setLocalDate(LocalDate nextDate) {
        LocalDate old = this.localDate;
        this.localDate = nextDate;
        updating = true;
        try {
            if (nextDate != null) {
                monthChooser.setMonth(nextDate.getMonthValue() - 1);
                yearChooser.setYear(nextDate.getYear());
                dayChooser.setLocalDate(nextDate);
            }
        } finally {
            updating = false;
        }
        firePropertyChange("localDate", old, nextDate);
        firePropertyChange("date", JavaTimeConverters.toLegacyDate(old), JavaTimeConverters.toLegacyDate(nextDate));
        firePropertyChange("calendar", JavaTimeConverters.toLegacyCalendar(old, locale),
                JavaTimeConverters.toLegacyCalendar(nextDate, locale));
    }

    public Date getDate() {
        return JavaTimeConverters.toLegacyDate(localDate);
    }

    public void setDate(Date date) {
        setLocalDate(JavaTimeConverters.toLocalDate(date));
    }

    public Calendar getCalendar() {
        return JavaTimeConverters.toLegacyCalendar(localDate != null ? localDate : LocalDate.now(), locale);
    }

    public void setCalendar(Calendar c) {
        setLocalDate(JavaTimeConverters.toLocalDate(c));
    }

    public JDayChooser getDayChooser() {
        return dayChooser;
    }

    public JMonthChooser getMonthChooser() {
        return monthChooser;
    }

    public JYearChooser getYearChooser() {
        return yearChooser;
    }

    public void setThemeConfig(JCalendarThemeConfig theme) {
        if (theme != null) {
            setBackground(theme.surfaceBackground());
            dayChooser.setThemeConfig(theme);
        }
    }

    public void setHolidayProvider(HolidayProvider provider) {
        dayChooser.setHolidayProvider(provider);
    }

    public void addEvent(CalendarEvent event) {
        dayChooser.addEvent(event);
    }

    public void setFirstDayOfWeek(DayOfWeek firstDayOfWeek) {
        dayChooser.setFirstDayOfWeek(firstDayOfWeek);
    }

    public void setDisabledDates(Collection<LocalDate> dates) {
        dayChooser.setDisabledDates(dates);
    }

    public void setWeekendsDisabled(boolean disabled) {
        dayChooser.setWeekendsDisabled(disabled);
    }

    public void setSelectedDateRange(DateRange range) {
        dayChooser.setSelectedDateRange(range);
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }

    @Override
    public void setLocale(Locale l) {
        if (l != null) {
            Locale old = this.locale;
            this.locale = l;
            super.setLocale(l);
            if (monthChooser != null) {
                monthChooser.setLocale(l);
            }
            if (dayChooser != null) {
                dayChooser.setLocale(l);
            }
            if (todayButton != null && nullDateButton != null) {
                updateFooterTexts();
            }
            firePropertyChange("locale", old, l);
        }
    }

    public boolean isWeekOfYearVisible() {
        return dayChooser.isWeekOfYearVisible();
    }

    public void setWeekOfYearVisible(boolean visible) {
        dayChooser.setWeekOfYearVisible(visible);
    }

    public boolean isDecorationBackgroundVisible() {
        return dayChooser.isDecorationBackgroundVisible();
    }

    public void setDecorationBackgroundVisible(boolean visible) {
        dayChooser.setDecorationBackgroundVisible(visible);
    }

    public boolean isDecorationBordersVisible() {
        return dayChooser.isDecorationBordersVisible();
    }

    public void setDecorationBordersVisible(boolean visible) {
        dayChooser.setDecorationBordersVisible(visible);
    }

    public Color getDecorationBackgroundColor() {
        return dayChooser.getDecorationBackgroundColor();
    }

    public void setDecorationBackgroundColor(Color c) {
        dayChooser.setDecorationBackgroundColor(c);
    }

    public Color getSundayForeground() {
        return dayChooser.getSundayForeground();
    }

    public void setSundayForeground(Color c) {
        dayChooser.setSundayForeground(c);
    }

    public Color getWeekdayForeground() {
        return dayChooser.getWeekdayForeground();
    }

    public void setWeekdayForeground(Color c) {
        dayChooser.setWeekdayForeground(c);
    }

    public int getMaxDayCharacters() {
        return dayChooser.getMaxDayCharacters();
    }

    public void setMaxDayCharacters(int max) {
        dayChooser.setMaxDayCharacters(max);
    }

    public void setSelectableDateRange(Date min, Date max) {
        dayChooser.setSelectableDateRange(min, max);
    }

    public Date getMinSelectableDate() {
        return dayChooser.getMinSelectableDate();
    }

    public void setMinSelectableDate(Date min) {
        dayChooser.setMinSelectableDate(min);
    }

    public Date getMaxSelectableDate() {
        return dayChooser.getMaxSelectableDate();
    }

    public void setMaxSelectableDate(Date max) {
        dayChooser.setMaxSelectableDate(max);
    }

    public boolean isTodayButtonVisible() {
        return todayButtonVisible;
    }

    public void setTodayButtonVisible(boolean visible) {
        this.todayButtonVisible = visible;
        updateFooterVisibility();
    }

    public boolean isNullDateButtonVisible() {
        return nullDateButtonVisible;
    }

    public void setNullDateButtonVisible(boolean visible) {
        this.nullDateButtonVisible = visible;
        updateFooterVisibility();
    }

    public String getTodayButtonText() {
        return todayButtonText != null ? todayButtonText : JCalendarMessages.todayText(getLocale());
    }

    public void setTodayButtonText(String text) {
        this.todayButtonText = text;
        updateFooterTexts();
    }

    public String getNullDateButtonText() {
        return nullDateButtonText != null ? nullDateButtonText : JCalendarMessages.nullDateText(getLocale());
    }

    public void setNullDateButtonText(String text) {
        this.nullDateButtonText = text;
        updateFooterTexts();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (dayChooser != null) {
            dayChooser.setEnabled(enabled);
        }
        if (monthChooser != null) {
            monthChooser.setEnabled(enabled);
        }
        if (yearChooser != null) {
            yearChooser.setEnabled(enabled);
        }
        if (prevMonthButton != null) {
            prevMonthButton.setEnabled(enabled);
        }
        if (nextMonthButton != null) {
            nextMonthButton.setEnabled(enabled);
        }
        if (todayButton != null) {
            todayButton.setEnabled(enabled);
        }
        if (nullDateButton != null) {
            nullDateButton.setEnabled(enabled);
        }
    }

    private void updateFooterTexts() {
        todayButton.setText(getTodayButtonText());
        nullDateButton.setText(getNullDateButtonText());
    }

    private void updateFooterVisibility() {
        todayButton.setVisible(todayButtonVisible);
        nullDateButton.setVisible(nullDateButtonVisible);
        footerPanel.setVisible(todayButtonVisible || nullDateButtonVisible);
        revalidate();
    }
}

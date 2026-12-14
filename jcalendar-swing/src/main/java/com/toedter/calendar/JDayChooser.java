/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (java.time.LocalDate, HolidayProvider, CalendarEvent, themes, keyboard navigation).
 */
package com.toedter.calendar;

import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.HolidayProvider;
import com.toedter.calendar.core.HolidayProvider.CalendarEvent;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class JDayChooser extends JPanel {

    private static final long serialVersionUID = 5876398337018781820L;

    private LocalDate selectedDate;
    private YearMonth displayedMonth;
    private Locale locale;
    private DayOfWeek firstDayOfWeek;
    private boolean weekOfYearVisible;
    private boolean dayBordersVisible = true;
    private boolean decorationBackgroundVisible = true;
    private boolean decorationBordersVisible = false;
    private boolean alwaysFireDayProperty = false;
    private int maxDayCharacters = 0;

    private JCalendarThemeConfig theme = JCalendarThemeConfig.light();
    private Color sundayForeground;
    private Color weekdayForeground;
    private Color decorationBackgroundColor;

    private final MinMaxDateEvaluator minMaxDateEvaluator = new MinMaxDateEvaluator();
    private final List<IDateEvaluator> dateEvaluators = new ArrayList<>();
    private final List<CalendarEvent> events = new ArrayList<>();
    private final Set<LocalDate> disabledDates = new HashSet<>();
    private boolean weekendsDisabled = false;
    private DateRange selectedDateRange;
    private HolidayProvider holidayProvider;

    private final JPanel weekHeaderPanel = new JPanel();
    private final JPanel gridPanel = new JPanel();

    public JDayChooser() {
        this(false);
    }

    public JDayChooser(boolean weekOfYearVisible) {
        super(new BorderLayout(0, 4));
        setName("JDayChooser");
        this.locale = Locale.getDefault();
        this.firstDayOfWeek = WeekFields.of(locale).getFirstDayOfWeek();
        this.weekOfYearVisible = weekOfYearVisible;
        this.selectedDate = LocalDate.now();
        this.displayedMonth = YearMonth.from(selectedDate);
        this.sundayForeground = theme.sundayForeground();
        this.weekdayForeground = theme.weekdayForeground();
        this.decorationBackgroundColor = theme.headerBackground();
        this.dateEvaluators.add(minMaxDateEvaluator);

        setOpaque(true);
        setBackground(theme.surfaceBackground());
        add(weekHeaderPanel, BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
        rebuildGrid();
    }

    public void setThemeConfig(JCalendarThemeConfig themeConfig) {
        if (themeConfig != null) {
            this.theme = themeConfig;
            this.sundayForeground = themeConfig.sundayForeground();
            this.weekdayForeground = themeConfig.weekdayForeground();
            this.decorationBackgroundColor = themeConfig.headerBackground();
            setBackground(themeConfig.surfaceBackground());
            rebuildGrid();
        }
    }

    public JCalendarThemeConfig getThemeConfig() {
        return theme;
    }

    public JPanel getDayPanel() {
        return gridPanel;
    }

    public void setHolidayProvider(HolidayProvider provider) {
        this.holidayProvider = provider;
        rebuildGrid();
    }

    public HolidayProvider getHolidayProvider() {
        return holidayProvider;
    }

    public void addEvent(CalendarEvent event) {
        if (event != null) {
            events.add(event);
            rebuildGrid();
        }
    }

    public void clearEvents() {
        events.clear();
        rebuildGrid();
    }

    public List<CalendarEvent> getEventsFor(LocalDate date) {
        return events.stream().filter(e -> e.date().equals(date)).toList();
    }

    public void addDateEvaluator(IDateEvaluator evaluator) {
        if (evaluator != null && !dateEvaluators.contains(evaluator)) {
            dateEvaluators.add(evaluator);
            rebuildGrid();
        }
    }

    public void removeDateEvaluator(IDateEvaluator evaluator) {
        if (dateEvaluators.remove(evaluator)) {
            rebuildGrid();
        }
    }

    public void setDisabledDates(Collection<LocalDate> dates) {
        disabledDates.clear();
        if (dates != null) {
            disabledDates.addAll(dates);
        }
        rebuildGrid();
    }

    public void addDisabledDate(LocalDate date) {
        if (date != null && disabledDates.add(date)) {
            rebuildGrid();
        }
    }

    public Set<LocalDate> getDisabledDates() {
        return Collections.unmodifiableSet(disabledDates);
    }

    public boolean isWeekendsDisabled() {
        return weekendsDisabled;
    }

    public void setWeekendsDisabled(boolean weekendsDisabled) {
        if (this.weekendsDisabled != weekendsDisabled) {
            this.weekendsDisabled = weekendsDisabled;
            rebuildGrid();
        }
    }

    public DateRange getSelectedDateRange() {
        return selectedDateRange;
    }

    public void setSelectedDateRange(DateRange range) {
        this.selectedDateRange = range;
        if (range != null) {
            this.displayedMonth = YearMonth.from(range.startDate());
        }
        rebuildGrid();
    }

    public LocalDate getLocalDate() {
        return selectedDate;
    }

    public void setLocalDate(LocalDate date) {
        if (date == null) {
            return;
        }
        LocalDate old = this.selectedDate;
        this.selectedDate = date;
        this.displayedMonth = YearMonth.from(date);
        rebuildGrid();
        if (alwaysFireDayProperty || !date.equals(old)) {
            firePropertyChange("day", old != null ? old.getDayOfMonth() : 0, date.getDayOfMonth());
            firePropertyChange("localDate", old, date);
        }
    }

    public void setDay(int d) {
        int clamped = Math.max(1, Math.min(displayedMonth.lengthOfMonth(), d));
        setLocalDate(displayedMonth.atDay(clamped));
    }

    public int getDay() {
        return selectedDate.getDayOfMonth();
    }

    public void setMonth(int monthZeroBased) {
        int month1 = Math.max(1, Math.min(12, monthZeroBased + 1));
        this.displayedMonth = YearMonth.of(displayedMonth.getYear(), month1);
        int clampedDay = Math.min(selectedDate.getDayOfMonth(), displayedMonth.lengthOfMonth());
        this.selectedDate = displayedMonth.atDay(clampedDay);
        rebuildGrid();
    }

    public void setYear(int year) {
        int safeYear = Math.max(1, Math.min(9999, year));
        this.displayedMonth = YearMonth.of(safeYear, displayedMonth.getMonthValue());
        int clampedDay = Math.min(selectedDate.getDayOfMonth(), displayedMonth.lengthOfMonth());
        this.selectedDate = displayedMonth.atDay(clampedDay);
        rebuildGrid();
    }

    public void setCalendar(Calendar calendar) {
        if (calendar != null) {
            setLocalDate(JavaTimeConverters.toLocalDate(calendar));
        }
    }

    public void setFirstDayOfWeek(DayOfWeek firstDayOfWeek) {
        if (firstDayOfWeek != null) {
            this.firstDayOfWeek = firstDayOfWeek;
            rebuildGrid();
        }
    }

    public DayOfWeek getFirstDayOfWeek() {
        return firstDayOfWeek;
    }

    public void setAlwaysFireDayProperty(boolean alwaysFire) {
        this.alwaysFireDayProperty = alwaysFire;
    }

    public boolean isWeekOfYearVisible() {
        return weekOfYearVisible;
    }

    public void setWeekOfYearVisible(boolean weekOfYearVisible) {
        boolean old = this.weekOfYearVisible;
        this.weekOfYearVisible = weekOfYearVisible;
        rebuildGrid();
        firePropertyChange("weekOfYearVisible", old, weekOfYearVisible);
    }

    public boolean isDayBordersVisible() {
        return dayBordersVisible;
    }

    public void setDayBordersVisible(boolean dayBordersVisible) {
        this.dayBordersVisible = dayBordersVisible;
        rebuildGrid();
    }

    public boolean isDecorationBackgroundVisible() {
        return decorationBackgroundVisible;
    }

    public void setDecorationBackgroundVisible(boolean visible) {
        this.decorationBackgroundVisible = visible;
        rebuildGrid();
    }

    public boolean isDecorationBordersVisible() {
        return decorationBordersVisible;
    }

    public void setDecorationBordersVisible(boolean visible) {
        this.decorationBordersVisible = visible;
        rebuildGrid();
    }

    public int getMaxDayCharacters() {
        return maxDayCharacters;
    }

    public void setMaxDayCharacters(int maxDayCharacters) {
        this.maxDayCharacters = Math.max(0, Math.min(4, maxDayCharacters));
        rebuildGrid();
    }

    public Color getSundayForeground() {
        return sundayForeground;
    }

    public void setSundayForeground(Color color) {
        if (color != null) {
            this.sundayForeground = color;
            rebuildGrid();
        }
    }

    public Color getWeekdayForeground() {
        return weekdayForeground;
    }

    public void setWeekdayForeground(Color color) {
        if (color != null) {
            this.weekdayForeground = color;
            rebuildGrid();
        }
    }

    public Color getDecorationBackgroundColor() {
        return decorationBackgroundColor;
    }

    public void setDecorationBackgroundColor(Color color) {
        if (color != null) {
            this.decorationBackgroundColor = color;
            rebuildGrid();
        }
    }

    public void setSelectableDateRange(Date min, Date max) {
        minMaxDateEvaluator.setMinSelectableDate(min);
        minMaxDateEvaluator.setMaxSelectableDate(max);
        rebuildGrid();
    }

    public Date setMinSelectableDate(Date min) {
        Date result = minMaxDateEvaluator.setMinSelectableDate(min);
        rebuildGrid();
        return result;
    }

    public Date setMaxSelectableDate(Date max) {
        Date result = minMaxDateEvaluator.setMaxSelectableDate(max);
        rebuildGrid();
        return result;
    }

    public Date getMinSelectableDate() {
        return minMaxDateEvaluator.getMinSelectableDate();
    }

    public Date getMaxSelectableDate() {
        return minMaxDateEvaluator.getMaxSelectableDate();
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }

    @Override
    public void setLocale(Locale locale) {
        if (locale != null) {
            this.locale = locale;
            this.firstDayOfWeek = WeekFields.of(locale).getFirstDayOfWeek();
            super.setLocale(locale);
            rebuildGrid();
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        rebuildGrid();
    }

    private void rebuildGrid() {
        if (displayedMonth == null || firstDayOfWeek == null || weekHeaderPanel == null || gridPanel == null) {
            return;
        }
        int cols = weekOfYearVisible ? 8 : 7;
        weekHeaderPanel.removeAll();
        weekHeaderPanel.setLayout(new GridLayout(1, cols, 2, 2));
        weekHeaderPanel.setOpaque(decorationBackgroundVisible);
        weekHeaderPanel.setBackground(decorationBackgroundColor);
        if (decorationBordersVisible) {
            weekHeaderPanel.setBorder(BorderFactory.createLineBorder(theme.borderColor()));
        } else {
            weekHeaderPanel.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        }

        if (weekOfYearVisible) {
            JLabel wk = new JLabel(JCalendarMessages.get(getLocale(), "weekHeader.text", "Wk"), SwingConstants.CENTER);
            wk.setFont(theme.scaledFont(Font.BOLD, -1f));
            wk.setForeground(theme.mutedForeground());
            weekHeaderPanel.add(wk);
        }

        for (int i = 0; i < 7; i++) {
            DayOfWeek dow = firstDayOfWeek.plus(i);
            String name = dow.getDisplayName(maxDayCharacters == 1 ? TextStyle.NARROW : TextStyle.SHORT, getLocale());
            name = name.replace(".", "");
            int limit = maxDayCharacters > 0 ? Math.min(maxDayCharacters, name.length()) : Math.min(2, name.length());
            JLabel lbl = new JLabel(name.substring(0, limit), SwingConstants.CENTER);
            lbl.setFont(theme.scaledFont(Font.BOLD, -1f));
            lbl.setForeground(dow == DayOfWeek.SUNDAY ? sundayForeground : weekdayForeground);
            weekHeaderPanel.add(lbl);
        }

        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(6, cols, 2, 2));
        gridPanel.setOpaque(true);
        gridPanel.setBackground(theme.surfaceBackground());

        LocalDate firstOfMonth = displayedMonth.atDay(1);
        int offset = Math.floorMod(firstOfMonth.getDayOfWeek().getValue() - firstDayOfWeek.getValue(), 7);
        int lengthOfMonth = displayedMonth.lengthOfMonth();
        WeekFields weekFields = WeekFields.of(firstDayOfWeek, 4);
        LocalDate today = LocalDate.now();

        int dayCounter = 1 - offset;
        for (int row = 0; row < 6; row++) {
            LocalDate rowSample = (dayCounter >= 1 && dayCounter <= lengthOfMonth)
                    ? displayedMonth.atDay(dayCounter)
                    : (dayCounter < 1 ? firstOfMonth : null);

            if (weekOfYearVisible) {
                String wkText = rowSample != null ? Integer.toString(rowSample.get(weekFields.weekOfWeekBasedYear())) : "";
                JLabel wkLabel = new JLabel(wkText, SwingConstants.CENTER);
                wkLabel.setOpaque(decorationBackgroundVisible);
                wkLabel.setBackground(decorationBackgroundColor);
                wkLabel.setForeground(weekdayForeground);
                wkLabel.setFont(theme.scaledFont(Font.PLAIN, -1f));
                gridPanel.add(wkLabel);
            }

            for (int col = 0; col < 7; col++) {
                if (dayCounter >= 1 && dayCounter <= lengthOfMonth) {
                    LocalDate cellDate = displayedMonth.atDay(dayCounter);
                    gridPanel.add(createDayButton(cellDate, today));
                } else {
                    JLabel empty = new JLabel("");
                    gridPanel.add(empty);
                }
                dayCounter++;
            }
        }

        revalidate();
        repaint();
    }

    private JButton createDayButton(LocalDate cellDate, LocalDate today) {
        List<CalendarEvent> cellEvents = getEventsFor(cellDate);
        JButton btn = new JButton(Integer.toString(cellDate.getDayOfMonth())) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!cellEvents.isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    try {
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int dotSize = 5;
                        int total = Math.min(3, cellEvents.size());
                        int startX = (getWidth() - (total * (dotSize + 2) - 2)) / 2;
                        int y = getHeight() - dotSize - 2;
                        for (int i = 0; i < total; i++) {
                            g2.setColor(cellEvents.get(i).indicatorColor());
                            g2.fillOval(startX + i * (dotSize + 2), y, dotSize, dotSize);
                        }
                    } finally {
                        g2.dispose();
                    }
                }
            }
        };

        btn.setFont(theme.scaledFont(cellDate.equals(selectedDate) ? Font.BOLD : Font.PLAIN, 0f));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(dayBordersVisible
                ? BorderFactory.createLineBorder(theme.borderColor())
                : BorderFactory.createEmptyBorder(2, 2, 2, 2));

        boolean invalid = false;
        boolean special = false;
        Color fg = cellDate.getDayOfWeek() == DayOfWeek.SUNDAY ? sundayForeground : theme.primaryForeground();
        Color bg = theme.surfaceBackground();
        String tooltip = null;

        Date legacyDate = JavaTimeConverters.toLegacyDate(cellDate);
        for (IDateEvaluator evaluator : dateEvaluators) {
            if (evaluator.isInvalid(legacyDate)) {
                invalid = true;
                if (evaluator.getInvalidForegroundColor() != null) {
                    fg = evaluator.getInvalidForegroundColor();
                } else {
                    fg = theme.invalidForeground();
                }
                if (evaluator.getInvalidBackroundColor() != null) {
                    bg = evaluator.getInvalidBackroundColor();
                }
                tooltip = evaluator.getInvalidTooltip();
                break;
            }
            if (evaluator.isSpecial(legacyDate)) {
                special = true;
                if (evaluator.getSpecialForegroundColor() != null) {
                    fg = evaluator.getSpecialForegroundColor();
                }
                if (evaluator.getSpecialBackroundColor() != null) {
                    bg = evaluator.getSpecialBackroundColor();
                }
                tooltip = evaluator.getSpecialTooltip();
            }
        }

        if (disabledDates.contains(cellDate)
                || (weekendsDisabled && (cellDate.getDayOfWeek() == DayOfWeek.SATURDAY
                || cellDate.getDayOfWeek() == DayOfWeek.SUNDAY))) {
            invalid = true;
            fg = theme.invalidForeground();
        }

        if (!invalid && holidayProvider != null) {
            Optional<String> holiday = holidayProvider.getHolidayName(cellDate);
            if (holiday.isPresent()) {
                special = true;
                fg = theme.holidayForeground();
                bg = theme.holidayBackground();
                tooltip = holiday.get();
            }
        }

        if (!cellEvents.isEmpty()) {
            String eventSummary = cellEvents.stream().map(CalendarEvent::title).reduce((a, b) -> a + "; " + b).orElse("");
            tooltip = tooltip == null ? eventSummary : tooltip + " — " + eventSummary;
        }

        boolean isRangeEndpoint = selectedDateRange != null
                && (cellDate.equals(selectedDateRange.startDate()) || cellDate.equals(selectedDateRange.endDate()));
        boolean isInRange = selectedDateRange != null && selectedDateRange.contains(cellDate);

        if (cellDate.equals(selectedDate) || isRangeEndpoint) {
            btn.setBackground(theme.accentColor());
            btn.setForeground(theme.accentForeground());
        } else if (isInRange) {
            btn.setBackground(theme.rangeHighlightBackground());
            btn.setForeground(theme.accentColor());
        } else {
            btn.setBackground(bg);
            btn.setForeground(fg);
            if (cellDate.equals(today)) {
                btn.setBorder(BorderFactory.createLineBorder(theme.accentColor(), 2));
            }
        }

        btn.setEnabled(isEnabled() && !invalid);
        if (tooltip != null) {
            btn.setToolTipText(tooltip);
        }
        btn.getAccessibleContext().setAccessibleName(cellDate.toString() + (special ? " (especial)" : ""));
        btn.addActionListener(e -> setLocalDate(cellDate));
        btn.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT -> setLocalDate(selectedDate.minusDays(1));
                    case KeyEvent.VK_RIGHT -> setLocalDate(selectedDate.plusDays(1));
                    case KeyEvent.VK_UP -> setLocalDate(selectedDate.minusWeeks(1));
                    case KeyEvent.VK_DOWN -> setLocalDate(selectedDate.plusWeeks(1));
                    default -> { }
                }
            }
        });
        return btn;
    }
}

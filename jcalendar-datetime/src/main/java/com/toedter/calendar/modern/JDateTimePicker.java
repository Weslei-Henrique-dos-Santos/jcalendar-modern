/*
 * JCalendar Modern - JDateTimePicker (LocalDateTime)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.modern;

import com.toedter.calendar.JCalendar;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.theme.FlatLafBridge;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import com.toedter.calendar.theme.VectorIcons;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.beans.Beans;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * Standalone professional date and time picker backed by {@link LocalDateTime}.
 * Combines editable formatted input, strict validation, min/max bounds, visual calendar &amp; clock popup,
 * cancel/Escape rollback, and quick Now / Clear controls without requiring {@code JDateChooser}.
 */
public class JDateTimePicker extends JPanel {

    private static final long serialVersionUID = 1L;

    private LocalDateTime dateTime;
    private LocalDateTime minimumDateTime;
    private LocalDateTime maximumDateTime;
    private LocalDateTime snapshotBeforePopup;
    private boolean timeVisible = true;
    private boolean secondsVisible = false;
    private boolean use24HourFormat = true;
    private int minuteStep = 1;
    private String customPattern;
    private Locale locale = Locale.forLanguageTag("pt-BR");
    private boolean updatingFromModel = false;

    private final JTextField editorField;
    private final JButton triggerButton;
    private final JPopupMenu popup;
    private final JCalendar calendar;
    private final JTimePicker timePicker;
    private final JButton nowButton;
    private final JButton clearButton;
    private final JButton cancelButton;

    public JDateTimePicker() {
        this(LocalDateTime.now().withSecond(0).withNano(0));
    }

    public JDateTimePicker(LocalDateTime initialDateTime) {
        super(new BorderLayout(4, 0));
        setName("JDateTimePicker");
        this.dateTime = initialDateTime != null ? initialDateTime.withNano(0) : null;

        // 1. Instantiate all final Swing components BEFORE attaching any listeners/lambdas
        this.editorField = new JTextField(18);
        this.triggerButton = new JButton(VectorIcons.calendarIcon(16, null));
        this.calendar = new JCalendar();
        this.timePicker = new JTimePicker(this.dateTime != null ? this.dateTime.toLocalTime() : LocalTime.of(9, 0));
        this.nowButton = new JButton(JCalendarMessages.nowText(locale));
        this.clearButton = new JButton(JCalendarMessages.clearText(locale));
        this.cancelButton = new JButton(JCalendarMessages.cancelText(locale));
        this.popup = new JPopupMenu();

        // 2. Configure component appearance and initial model sync
        FlatLafBridge.applyFlatClientProperties(editorField, 6);
        this.triggerButton.setMargin(new Insets(2, 6, 2, 6));
        this.triggerButton.setPreferredSize(new Dimension(32, 28));
        this.triggerButton.setFocusPainted(false);
        this.triggerButton.getAccessibleContext().setAccessibleName("Abrir seletor de data e hora");
        FlatLafBridge.applyFlatClientProperties(triggerButton, 6);

        this.calendar.setLocale(locale);
        if (this.dateTime != null) {
            this.calendar.setLocalDate(this.dateTime.toLocalDate());
        }
        this.timePicker.setAnalogClockVisible(true);

        JPanel popupContent = new JPanel(new BorderLayout(8, 8));
        popupContent.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        popupContent.add(calendar, BorderLayout.CENTER);
        popupContent.add(timePicker, BorderLayout.EAST);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionBar.add(cancelButton);
        actionBar.add(clearButton);
        actionBar.add(nowButton);
        popupContent.add(actionBar, BorderLayout.SOUTH);

        this.popup.setLightWeightPopupEnabled(true);
        this.popup.add(popupContent);

        // 3. Register listeners safely after all final fields are definitely assigned
        this.editorField.addActionListener(e -> parseEditorText());
        this.editorField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                parseEditorText();
            }
        });

        this.nowButton.addActionListener(e -> {
            LocalDateTime now = LocalDateTime.now().withNano(0);
            if (!secondsVisible) {
                now = now.withSecond(0);
            }
            if (isWithinBounds(now)) {
                setDateTime(now);
                closePopup();
            } else {
                showOutOfRangeFeedback();
            }
        });

        this.clearButton.addActionListener(e -> {
            setDateTime(null);
            closePopup();
        });

        this.cancelButton.addActionListener(e -> cancelPopupSelection());

        popupContent.registerKeyboardAction(
                e -> cancelPopupSelection(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        );

        calendar.addPropertyChangeListener("localDate", evt -> {
            if (updatingFromModel) {
                return;
            }
            if (evt.getNewValue() instanceof LocalDate pickedDate) {
                LocalTime activeTime = timeVisible ? timePicker.getTime() : LocalTime.MIDNIGHT;
                LocalDateTime candidate = LocalDateTime.of(pickedDate, activeTime);
                if (!isWithinBounds(candidate)) {
                    candidate = clampTimeForDate(pickedDate, activeTime);
                }
                setDateTime(candidate);
            }
        });

        timePicker.addPropertyChangeListener("time", evt -> {
            if (updatingFromModel) {
                return;
            }
            if (evt.getNewValue() instanceof LocalTime pickedTime) {
                LocalDate baseDate = this.dateTime != null ? this.dateTime.toLocalDate() : LocalDate.now();
                setDateTime(LocalDateTime.of(baseDate, pickedTime));
            }
        });

        triggerButton.addActionListener(e -> togglePopup());

        add(editorField, BorderLayout.CENTER);
        add(triggerButton, BorderLayout.EAST);
        refreshEditorDisplay();
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime nextDateTime) {
        LocalDateTime normalized = nextDateTime != null ? nextDateTime.withNano(0) : null;
        if (normalized != null && !isWithinBounds(normalized)) {
            showOutOfRangeFeedback();
            return;
        }
        LocalDateTime old = this.dateTime;
        this.dateTime = normalized;
        updatingFromModel = true;
        try {
            if (this.dateTime != null) {
                calendar.setLocalDate(this.dateTime.toLocalDate());
                updateTimeBoundsForDate(this.dateTime.toLocalDate());
                timePicker.setTime(this.dateTime.toLocalTime());
            } else {
                updateTimeBoundsForDate(null);
            }
            refreshEditorDisplay();
        } finally {
            updatingFromModel = false;
        }
        if (!Objects.equals(old, this.dateTime)) {
            firePropertyChange("dateTime", old, this.dateTime);
        }
    }

    public LocalDateTime getMinimumDateTime() {
        return minimumDateTime;
    }

    public void setMinimumDateTime(LocalDateTime minimumDateTime) {
        this.minimumDateTime = minimumDateTime != null ? minimumDateTime.withNano(0) : null;
        calendar.setMinSelectableDate(
                this.minimumDateTime != null
                        ? JavaTimeConverters.toLegacyDate(this.minimumDateTime.toLocalDate())
                        : null);
        updateTimeBoundsForDate(this.dateTime != null ? this.dateTime.toLocalDate() : null);
    }

    public LocalDateTime getMaximumDateTime() {
        return maximumDateTime;
    }

    public void setMaximumDateTime(LocalDateTime maximumDateTime) {
        this.maximumDateTime = maximumDateTime != null ? maximumDateTime.withNano(0) : null;
        calendar.setMaxSelectableDate(
                this.maximumDateTime != null
                        ? JavaTimeConverters.toLegacyDate(this.maximumDateTime.toLocalDate())
                        : null);
        updateTimeBoundsForDate(this.dateTime != null ? this.dateTime.toLocalDate() : null);
    }

    public boolean isTimeVisible() {
        return timeVisible;
    }

    public void setTimeVisible(boolean visible) {
        this.timeVisible = visible;
        timePicker.setVisible(visible);
        refreshEditorDisplay();
    }

    public boolean isSecondsVisible() {
        return secondsVisible;
    }

    public void setSecondsVisible(boolean visible) {
        this.secondsVisible = visible;
        timePicker.setSecondsVisible(visible);
        refreshEditorDisplay();
    }

    public boolean isUse24HourFormat() {
        return use24HourFormat;
    }

    public void setUse24HourFormat(boolean use24HourFormat) {
        this.use24HourFormat = use24HourFormat;
        timePicker.setUse24HourFormat(use24HourFormat);
        refreshEditorDisplay();
    }

    public int getMinuteStep() {
        return minuteStep;
    }

    public void setMinuteStep(int step) {
        this.minuteStep = step;
        timePicker.setMinuteStep(step);
    }

    public String getDateTimeFormatPattern() {
        return customPattern;
    }

    public void setDateTimeFormatPattern(String pattern) {
        this.customPattern = pattern;
        refreshEditorDisplay();
    }

    public void setThemeConfig(JCalendarThemeConfig theme) {
        calendar.setThemeConfig(theme);
        timePicker.setThemeConfig(theme);
    }

    public JCalendar getCalendar() {
        return calendar;
    }

    public JTimePicker getTimePicker() {
        return timePicker;
    }

    public boolean isPopupVisible() {
        return popup.isVisible();
    }

    public void openPopup() {
        if (!isEnabled() || Beans.isDesignTime()) {
            return;
        }
        Runnable task = () -> {
            snapshotBeforePopup = this.dateTime;
            if (!popup.isVisible() && isShowing()) {
                popup.show(this, 0, getHeight() + 2);
            }
        };
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    public void closePopup() {
        if (popup.isVisible()) {
            popup.setVisible(false);
        }
    }

    /**
     * Cancels the active popup selection and restores the {@link LocalDateTime}
     * value captured when the popup was opened.
     */
    public void cancelPopupSelection() {
        setDateTime(snapshotBeforePopup);
        closePopup();
    }

    private void togglePopup() {
        if (!isEnabled()) {
            return;
        }
        if (popup.isVisible()) {
            closePopup();
        } else {
            openPopup();
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (!enabled && popup != null) {
            closePopup();
        }
        if (editorField != null) {
            editorField.setEnabled(enabled);
        }
        if (triggerButton != null) {
            triggerButton.setEnabled(enabled);
        }
        if (calendar != null) {
            calendar.setEnabled(enabled);
        }
        if (timePicker != null) {
            timePicker.setEnabled(enabled);
        }
        if (nowButton != null) {
            nowButton.setEnabled(enabled);
        }
        if (clearButton != null) {
            clearButton.setEnabled(enabled);
        }
        if (cancelButton != null) {
            cancelButton.setEnabled(enabled);
        }
    }

    @Override
    public Locale getLocale() {
        return locale != null ? locale : super.getLocale();
    }

    @Override
    public void setLocale(Locale l) {
        if (l != null) {
            this.locale = l;
            super.setLocale(l);
            if (calendar != null) {
                calendar.setLocale(l);
            }
            if (nowButton != null) {
                nowButton.setText(JCalendarMessages.nowText(l));
            }
            if (clearButton != null) {
                clearButton.setText(JCalendarMessages.clearText(l));
            }
            if (cancelButton != null) {
                cancelButton.setText(JCalendarMessages.cancelText(l));
            }
            if (editorField != null) {
                refreshEditorDisplay();
            }
        }
    }

    public boolean isWithinBounds(LocalDateTime candidate) {
        if (candidate == null) {
            return true;
        }
        if (minimumDateTime != null && candidate.isBefore(minimumDateTime)) {
            return false;
        }
        return maximumDateTime == null || !candidate.isAfter(maximumDateTime);
    }

    private void updateTimeBoundsForDate(LocalDate activeDate) {
        if (activeDate == null) {
            timePicker.setMinimumTime(null);
            timePicker.setMaximumTime(null);
            return;
        }
        LocalTime minTime = (minimumDateTime != null && activeDate.equals(minimumDateTime.toLocalDate()))
                ? minimumDateTime.toLocalTime()
                : null;
        LocalTime maxTime = (maximumDateTime != null && activeDate.equals(maximumDateTime.toLocalDate()))
                ? maximumDateTime.toLocalTime()
                : null;
        timePicker.setMinimumTime(minTime);
        timePicker.setMaximumTime(maxTime);
    }

    private LocalDateTime clampTimeForDate(LocalDate date, LocalTime time) {
        LocalDateTime candidate = LocalDateTime.of(date, time);
        if (minimumDateTime != null && date.equals(minimumDateTime.toLocalDate()) && candidate.isBefore(minimumDateTime)) {
            return minimumDateTime;
        }
        if (maximumDateTime != null && date.equals(maximumDateTime.toLocalDate()) && candidate.isAfter(maximumDateTime)) {
            return maximumDateTime;
        }
        return candidate;
    }

    private void showOutOfRangeFeedback() {
        editorField.setForeground(new Color(0xDC2626));
        editorField.setToolTipText(JCalendarMessages.get(locale, "validation.outOfRange", "DateTime out of range"));
    }

    private DateTimeFormatter resolveFormatter() {
        if (customPattern != null && !customPattern.isBlank()) {
            String strict = customPattern.replace("yyyy", "uuuu");
            return DateTimeFormatter.ofPattern(strict, locale).withResolverStyle(ResolverStyle.STRICT);
        }
        String datePart = "de".equals(locale.getLanguage()) ? "dd.MM.uuuu" : "dd/MM/uuuu";
        if (!timeVisible) {
            return DateTimeFormatter.ofPattern(datePart, locale).withResolverStyle(ResolverStyle.STRICT);
        }
        String timePart = use24HourFormat
                ? (secondsVisible ? "HH:mm:ss" : "HH:mm")
                : (secondsVisible ? "hh:mm:ss a" : "hh:mm a");
        return DateTimeFormatter.ofPattern(datePart + " " + timePart, locale).withResolverStyle(ResolverStyle.STRICT);
    }

    private void refreshEditorDisplay() {
        if (dateTime == null) {
            editorField.setText("");
            editorField.setForeground(getForeground());
            editorField.setToolTipText(null);
            return;
        }
        editorField.setText(dateTime.format(resolveFormatter()));
        editorField.setForeground(getForeground());
        editorField.setToolTipText(null);
    }

    private void parseEditorText() {
        String text = editorField.getText().trim();
        if (text.isEmpty()) {
            setDateTime(null);
            return;
        }
        try {
            if (!timeVisible) {
                LocalDate parsedDate = LocalDate.parse(text, resolveFormatter());
                setDateTime(parsedDate.atStartOfDay());
            } else {
                LocalDateTime parsed = LocalDateTime.parse(text, resolveFormatter());
                setDateTime(parsed);
            }
        } catch (DateTimeParseException ex) {
            editorField.setForeground(new Color(0xDC2626));
            editorField.setToolTipText(JCalendarMessages.get(locale, "validation.invalidDate", "Invalid date/time"));
        }
    }
}

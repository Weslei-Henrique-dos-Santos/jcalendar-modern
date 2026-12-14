/*
 * JCalendar Modern - JDateRangePicker (LocalDate + Immutable DateRange)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.modern;

import com.toedter.calendar.JDateChooser;
import com.toedter.calendar.core.DateRange;
import com.toedter.calendar.core.DateRange.QuickPreset;
import com.toedter.calendar.core.JavaTimeConverters;
import com.toedter.calendar.i18n.JCalendarMessages;
import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;

/**
 * Date range selector backed by immutable {@link DateRange} and {@link LocalDate},
 * with built-in quick period presets, chronological order validation, and min/max bounds.
 */
public class JDateRangePicker extends JPanel {

    private static final long serialVersionUID = 1L;

    private DateRange range;
    private LocalDate minimumDate;
    private LocalDate maximumDate;
    private Locale locale = Locale.forLanguageTag("pt-BR");

    private final JComboBox<QuickPreset> presetCombo;
    private final JDateChooser startChooser;
    private final JDateChooser endChooser;
    private final JLabel validationLabel;
    private boolean updating;

    public JDateRangePicker() {
        this(QuickPreset.LAST_7_DAYS.resolve(LocalDate.now()));
    }

    public JDateRangePicker(DateRange initialRange) {
        super(new BorderLayout(6, 6));
        setName("JDateRangePicker");
        this.range = initialRange != null ? initialRange : DateRange.singleDay(LocalDate.now());

        this.presetCombo = new JComboBox<>(QuickPreset.values());
        this.presetCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof QuickPreset preset) {
                    setText(resolvePresetLabel(preset));
                }
                return this;
            }
        });
        this.startChooser = new JDateChooser(this.range.startDate());
        this.endChooser = new JDateChooser(this.range.endDate());
        this.validationLabel = new JLabel(" ");
        this.validationLabel.setForeground(new Color(0xDC2626));

        FlatLafBridge.applyFlatClientProperties(presetCombo, 6);

        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controlsRow.setOpaque(false);
        controlsRow.add(presetCombo);
        controlsRow.add(new JLabel("De:"));
        controlsRow.add(startChooser);
        controlsRow.add(new JLabel("Até:"));
        controlsRow.add(endChooser);

        presetCombo.addActionListener(e -> {
            if (updating) {
                return;
            }
            QuickPreset selected = (QuickPreset) presetCombo.getSelectedItem();
            if (selected != null && selected != QuickPreset.CUSTOM) {
                applyPreset(selected, LocalDate.now());
            }
        });

        startChooser.addPropertyChangeListener("localDate", e -> syncFromChoosers());
        endChooser.addPropertyChangeListener("localDate", e -> syncFromChoosers());

        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        add(controlsRow, BorderLayout.CENTER);
        add(validationLabel, BorderLayout.SOUTH);
    }

    public DateRange getDateRange() {
        return range;
    }

    public LocalDate getStartDate() {
        return range.startDate();
    }

    public LocalDate getEndDate() {
        return range.endDate();
    }

    public void setDateRange(DateRange nextRange) {
        if (nextRange == null) {
            throw new IllegalArgumentException("DateRange must not be null");
        }
        if (minimumDate != null && nextRange.startDate().isBefore(minimumDate)) {
            throw new IllegalArgumentException("Start date precedes minimumDate");
        }
        if (maximumDate != null && nextRange.endDate().isAfter(maximumDate)) {
            throw new IllegalArgumentException("End date exceeds maximumDate");
        }
        DateRange old = this.range;
        this.range = nextRange;
        updating = true;
        try {
            startChooser.setLocalDate(nextRange.startDate());
            endChooser.setLocalDate(nextRange.endDate());
            validationLabel.setText(" ");
        } finally {
            updating = false;
        }
        firePropertyChange("dateRange", old, nextRange);
    }

    public void applyPreset(QuickPreset preset, LocalDate referenceDate) {
        DateRange resolved = preset.resolve(referenceDate);
        if (minimumDate != null && resolved.startDate().isBefore(minimumDate)) {
            resolved = new DateRange(minimumDate, resolved.endDate().isBefore(minimumDate) ? minimumDate : resolved.endDate());
        }
        if (maximumDate != null && resolved.endDate().isAfter(maximumDate)) {
            resolved = new DateRange(resolved.startDate().isAfter(maximumDate) ? maximumDate : resolved.startDate(), maximumDate);
        }
        setDateRange(resolved);
    }

    public LocalDate getMinimumDate() {
        return minimumDate;
    }

    public void setMinimumDate(LocalDate minimumDate) {
        this.minimumDate = minimumDate;
        startChooser.setMinSelectableDate(JavaTimeConverters.toLegacyDate(minimumDate));
        endChooser.setMinSelectableDate(JavaTimeConverters.toLegacyDate(minimumDate));
    }

    public LocalDate getMaximumDate() {
        return maximumDate;
    }

    public void setMaximumDate(LocalDate maximumDate) {
        this.maximumDate = maximumDate;
        startChooser.setMaxSelectableDate(JavaTimeConverters.toLegacyDate(maximumDate));
        endChooser.setMaxSelectableDate(JavaTimeConverters.toLegacyDate(maximumDate));
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (presetCombo != null) {
            presetCombo.setEnabled(enabled);
        }
        if (startChooser != null) {
            startChooser.setEnabled(enabled);
        }
        if (endChooser != null) {
            endChooser.setEnabled(enabled);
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
            if (startChooser != null) {
                startChooser.setLocale(l);
            }
            if (endChooser != null) {
                endChooser.setLocale(l);
            }
            if (presetCombo != null) {
                presetCombo.repaint();
            }
        }
    }

    public String resolvePresetLabel(QuickPreset preset) {
        String key = switch (preset) {
            case TODAY -> "range.today";
            case YESTERDAY -> "range.yesterday";
            case LAST_7_DAYS -> "range.last7";
            case LAST_15_DAYS -> "range.last15";
            case LAST_30_DAYS -> "range.last30";
            case THIS_MONTH -> "range.thisMonth";
            case PREVIOUS_MONTH -> "range.previousMonth";
            case THIS_YEAR -> "range.thisYear";
            case PREVIOUS_YEAR -> "range.previousYear";
            case CUSTOM -> "range.custom";
        };
        return JCalendarMessages.get(locale, key, preset.name());
    }

    private void syncFromChoosers() {
        if (updating) {
            return;
        }
        LocalDate start = startChooser.getLocalDate();
        LocalDate end = endChooser.getLocalDate();
        if (start == null || end == null) {
            return;
        }
        if (end.isBefore(start)) {
            validationLabel.setText(JCalendarMessages.get(locale, "validation.invalidOrder",
                    "End date cannot be before start date"));
            return;
        }
        try {
            presetCombo.setSelectedItem(QuickPreset.CUSTOM);
            setDateRange(new DateRange(start, end));
        } catch (IllegalArgumentException ex) {
            validationLabel.setText(ex.getMessage());
        }
    }
}

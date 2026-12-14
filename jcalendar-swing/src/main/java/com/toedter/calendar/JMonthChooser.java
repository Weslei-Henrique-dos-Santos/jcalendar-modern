/*
 * Original Copyright (C) 1999 - 2011 Kai Toedter (LGPL v2.1)
 * Modernized for Java 21 (typed JComboBox<String>, java.time.Month).
 */
package com.toedter.calendar;

import com.toedter.calendar.theme.FlatLafBridge;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class JMonthChooser extends JPanel {

    private static final long serialVersionUID = -2028361332231218527L;

    private final boolean hasSpinner;
    private Locale locale;
    private int month;
    private JDayChooser dayChooser;
    private JYearChooser yearChooser;
    private final JComboBox<String> comboBox;
    private JSpinner spinner;
    private boolean updating;

    public JMonthChooser() {
        this(true);
    }

    public JMonthChooser(boolean hasSpinner) {
        super(new BorderLayout(4, 0));
        setName("JMonthChooser");
        this.hasSpinner = hasSpinner;
        this.locale = Locale.getDefault();
        this.comboBox = new JComboBox<>();
        FlatLafBridge.applyFlatClientProperties(comboBox, 6);

        comboBox.addItemListener(e -> {
            if (!updating && e.getStateChange() == ItemEvent.SELECTED) {
                int idx = comboBox.getSelectedIndex();
                if (idx >= 0) {
                    setMonth(idx);
                }
            }
        });

        initNames();

        if (hasSpinner) {
            spinner = new JSpinner(new SpinnerNumberModel(0, -1, 12, 1));
            spinner.setEditor(comboBox);
            spinner.addChangeListener(e -> {
                if (updating) {
                    return;
                }
                int val = (Integer) spinner.getValue();
                if (val > 11) {
                    if (yearChooser != null) {
                        yearChooser.setYear(yearChooser.getYear() + 1);
                    }
                    setMonth(0);
                } else if (val < 0) {
                    if (yearChooser != null) {
                        yearChooser.setYear(yearChooser.getYear() - 1);
                    }
                    setMonth(11);
                } else {
                    setMonth(val);
                }
            });
            add(spinner, BorderLayout.CENTER);
        } else {
            add(comboBox, BorderLayout.CENTER);
        }
    }

    public void initNames() {
        if (comboBox == null) {
            return;
        }
        updating = true;
        try {
            int current = Math.max(0, Math.min(11, month));
            comboBox.removeAllItems();
            Locale loc = getLocale();
            for (Month m : Month.values()) {
                String label = m.getDisplayName(TextStyle.FULL_STANDALONE, loc);
                if (!label.isEmpty()) {
                    label = Character.toUpperCase(label.charAt(0)) + label.substring(1);
                }
                comboBox.addItem(label);
            }
            comboBox.setSelectedIndex(current);
        } finally {
            updating = false;
        }
    }

    public void setMonth(int newMonth) {
        int clamped = Math.max(0, Math.min(11, newMonth));
        int oldMonth = this.month;
        this.month = clamped;
        updating = true;
        try {
            if (comboBox.getItemCount() == 12) {
                comboBox.setSelectedIndex(clamped);
            }
            if (spinner != null) {
                spinner.setValue(Integer.valueOf(clamped));
            }
        } finally {
            updating = false;
        }
        if (dayChooser != null) {
            dayChooser.setMonth(clamped);
        }
        if (oldMonth != clamped) {
            firePropertyChange("month", oldMonth, clamped);
        }
    }

    public int getMonth() {
        return month;
    }

    public void setDayChooser(JDayChooser dayChooser) {
        this.dayChooser = dayChooser;
    }

    public void setYearChooser(JYearChooser yearChooser) {
        this.yearChooser = yearChooser;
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
            initNames();
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        comboBox.setEnabled(enabled);
        if (spinner != null) {
            spinner.setEnabled(enabled);
        }
    }

    @Override
    public void setFont(Font font) {
        super.setFont(font);
        if (comboBox != null) {
            comboBox.setFont(font);
        }
    }

    public java.awt.Component getComboBox() {
        return comboBox;
    }

    public java.awt.Component getSpinner() {
        return spinner;
    }

    public boolean hasSpinner() {
        return hasSpinner;
    }
}

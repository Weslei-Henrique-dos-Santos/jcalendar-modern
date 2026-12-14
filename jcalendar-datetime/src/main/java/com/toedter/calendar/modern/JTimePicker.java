/*
 * JCalendar Modern - JTimePicker (LocalTime)
 * Licensed under GNU LGPL v2.1.
 */
package com.toedter.calendar.modern;

import com.toedter.calendar.theme.FlatLafBridge;
import com.toedter.calendar.theme.JCalendarThemeConfig;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 * Independent time picker backed by {@link LocalTime}, supporting 24h and 12h AM/PM formats,
 * optional seconds, configurable minute step, keyboard stepping, and an optional analog clock face.
 */
public class JTimePicker extends JPanel {

    private static final long serialVersionUID = 1L;

    private LocalTime time;
    private LocalTime minimumTime;
    private LocalTime maximumTime;
    private boolean use24HourFormat = true;
    private boolean secondsVisible = false;
    private boolean analogClockVisible = false;
    private int minuteStep = 1;
    private JCalendarThemeConfig theme = JCalendarThemeConfig.light();

    private final JSpinner hourSpinner;
    private final JSpinner minuteSpinner;
    private final JSpinner secondSpinner;
    private final JLabel secondColon;
    private final JComboBox<String> amPmCombo;
    private final AnalogClockPanel analogClock;
    private boolean updating;

    public JTimePicker() {
        this(LocalTime.now().withNano(0));
    }

    public JTimePicker(LocalTime initialTime) {
        super(new BorderLayout(8, 8));
        setName("JTimePicker");
        this.time = initialTime != null ? initialTime.withNano(0) : LocalTime.of(9, 0);

        this.hourSpinner = new JSpinner(new SpinnerNumberModel(this.time.getHour(), 0, 23, 1));
        this.minuteSpinner = new JSpinner(new SpinnerNumberModel(this.time.getMinute(), 0, 59, 1));
        this.secondSpinner = new JSpinner(new SpinnerNumberModel(this.time.getSecond(), 0, 59, 1));
        this.secondColon = new JLabel(":");
        this.amPmCombo = new JComboBox<>(new String[]{"AM", "PM"});
        this.analogClock = new AnalogClockPanel();

        hourSpinner.setEditor(new JSpinner.NumberEditor(hourSpinner, "00"));
        minuteSpinner.setEditor(new JSpinner.NumberEditor(minuteSpinner, "00"));
        secondSpinner.setEditor(new JSpinner.NumberEditor(secondSpinner, "00"));

        FlatLafBridge.applyFlatClientProperties(hourSpinner, 6);
        FlatLafBridge.applyFlatClientProperties(minuteSpinner, 6);
        FlatLafBridge.applyFlatClientProperties(secondSpinner, 6);
        FlatLafBridge.applyFlatClientProperties(amPmCombo, 6);

        JPanel digitalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        digitalPanel.setOpaque(false);
        digitalPanel.add(hourSpinner);
        digitalPanel.add(new JLabel(":"));
        digitalPanel.add(minuteSpinner);
        digitalPanel.add(secondColon);
        digitalPanel.add(secondSpinner);
        digitalPanel.add(amPmCombo);

        hourSpinner.addChangeListener(e -> syncFromControls());
        minuteSpinner.addChangeListener(e -> syncFromControls());
        secondSpinner.addChangeListener(e -> syncFromControls());
        amPmCombo.addActionListener(e -> syncFromControls());

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_UP) {
                    setTime(time.plusMinutes(minuteStep));
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    setTime(time.minusMinutes(minuteStep));
                }
            }
        });

        setOpaque(false);
        add(digitalPanel, BorderLayout.NORTH);
        add(analogClock, BorderLayout.CENTER);
        applyVisibility();
        syncControlsFromTime();
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime newTime) {
        if (newTime == null) {
            return;
        }
        LocalTime normalized = newTime.withNano(0);
        if (!isWithinBounds(normalized)) {
            syncControlsFromTime();
            return;
        }
        LocalTime old = this.time;
        this.time = normalized;
        syncControlsFromTime();
        analogClock.repaint();
        if (!normalized.equals(old)) {
            firePropertyChange("time", old, normalized);
        }
    }

    public LocalTime getMinimumTime() {
        return minimumTime;
    }

    public void setMinimumTime(LocalTime minimumTime) {
        this.minimumTime = minimumTime != null ? minimumTime.withNano(0) : null;
    }

    public LocalTime getMaximumTime() {
        return maximumTime;
    }

    public void setMaximumTime(LocalTime maximumTime) {
        this.maximumTime = maximumTime != null ? maximumTime.withNano(0) : null;
    }

    public boolean isWithinBounds(LocalTime candidate) {
        if (candidate == null) {
            return false;
        }
        if (minimumTime != null && candidate.isBefore(minimumTime)) {
            return false;
        }
        return maximumTime == null || !candidate.isAfter(maximumTime);
    }

    public boolean isUse24HourFormat() {
        return use24HourFormat;
    }

    public void setUse24HourFormat(boolean use24HourFormat) {
        this.use24HourFormat = use24HourFormat;
        updating = true;
        try {
            SpinnerNumberModel model = (SpinnerNumberModel) hourSpinner.getModel();
            if (use24HourFormat) {
                model.setMinimum(0);
                model.setMaximum(23);
            } else {
                model.setMinimum(1);
                model.setMaximum(12);
            }
        } finally {
            updating = false;
        }
        applyVisibility();
        syncControlsFromTime();
    }

    public boolean isSecondsVisible() {
        return secondsVisible;
    }

    public void setSecondsVisible(boolean secondsVisible) {
        this.secondsVisible = secondsVisible;
        applyVisibility();
    }

    public boolean isAnalogClockVisible() {
        return analogClockVisible;
    }

    public void setAnalogClockVisible(boolean analogClockVisible) {
        this.analogClockVisible = analogClockVisible;
        applyVisibility();
    }

    public int getMinuteStep() {
        return minuteStep;
    }

    public void setMinuteStep(int step) {
        if (step < 1 || step > 30) {
            throw new IllegalArgumentException("minuteStep must be between 1 and 30");
        }
        this.minuteStep = step;
        ((SpinnerNumberModel) minuteSpinner.getModel()).setStepSize(step);
    }

    public void setThemeConfig(JCalendarThemeConfig themeConfig) {
        if (themeConfig != null) {
            this.theme = themeConfig;
            analogClock.repaint();
        }
    }

    public String getFormattedTime() {
        String pattern = use24HourFormat
                ? (secondsVisible ? "HH:mm:ss" : "HH:mm")
                : (secondsVisible ? "hh:mm:ss a" : "hh:mm a");
        return time.format(DateTimeFormatter.ofPattern(pattern));
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (hourSpinner != null) {
            hourSpinner.setEnabled(enabled);
        }
        if (minuteSpinner != null) {
            minuteSpinner.setEnabled(enabled);
        }
        if (secondSpinner != null) {
            secondSpinner.setEnabled(enabled);
        }
        if (amPmCombo != null) {
            amPmCombo.setEnabled(enabled);
        }
        if (analogClock != null) {
            analogClock.setEnabled(enabled);
        }
    }

    private void applyVisibility() {
        secondColon.setVisible(secondsVisible);
        secondSpinner.setVisible(secondsVisible);
        amPmCombo.setVisible(!use24HourFormat);
        analogClock.setVisible(analogClockVisible);
        revalidate();
        repaint();
    }

    private void syncControlsFromTime() {
        updating = true;
        try {
            if (use24HourFormat) {
                hourSpinner.setValue(time.getHour());
            } else {
                int h12 = time.getHour() % 12;
                hourSpinner.setValue(h12 == 0 ? 12 : h12);
                amPmCombo.setSelectedIndex(time.getHour() >= 12 ? 1 : 0);
            }
            minuteSpinner.setValue(time.getMinute());
            secondSpinner.setValue(time.getSecond());
        } finally {
            updating = false;
        }
    }

    private void syncFromControls() {
        if (updating) {
            return;
        }
        int h = (Integer) hourSpinner.getValue();
        int m = (Integer) minuteSpinner.getValue();
        int s = secondsVisible ? (Integer) secondSpinner.getValue() : 0;
        if (!use24HourFormat) {
            boolean pm = amPmCombo.getSelectedIndex() == 1;
            h = (h % 12) + (pm ? 12 : 0);
        }
        setTime(LocalTime.of(h, m, s));
    }

    private final class AnalogClockPanel extends JPanel {
        private AnalogClockPanel() {
            setPreferredSize(new Dimension(148, 148));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            setToolTipText("Clique no mostrador para ajustar os minutos");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!JTimePicker.this.isEnabled()) {
                        return;
                    }
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    double angle = Math.toDegrees(Math.atan2(e.getY() - cy, e.getX() - cx)) + 90.0;
                    if (angle < 0) {
                        angle += 360.0;
                    }
                    int rawMinute = (int) Math.round(angle / 6.0) % 60;
                    int snapped = ((rawMinute + minuteStep / 2) / minuteStep * minuteStep) % 60;
                    setTime(LocalTime.of(time.getHour(), snapped, secondsVisible ? time.getSecond() : 0));
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int size = Math.min(getWidth(), getHeight()) - 12;
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                int r = size / 2;

                g2.setColor(theme.surfaceBackground());
                g2.fillOval(cx - r, cy - r, size, size);
                g2.setColor(theme.borderColor());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(cx - r, cy - r, size, size);

                g2.setFont(theme.scaledFont(Font.PLAIN, -2f));
                for (int i = 0; i < 12; i++) {
                    double angle = Math.toRadians(i * 30 - 90);
                    int x1 = cx + (int) ((r - 6) * Math.cos(angle));
                    int y1 = cy + (int) ((r - 6) * Math.sin(angle));
                    int x2 = cx + (int) ((r - 2) * Math.cos(angle));
                    int y2 = cy + (int) ((r - 2) * Math.sin(angle));
                    g2.setColor(theme.mutedForeground());
                    g2.drawLine(x1, y1, x2, y2);
                }

                double hourAngle = Math.toRadians(((time.getHour() % 12) + time.getMinute() / 60.0) * 30 - 90);
                double minAngle = Math.toRadians((time.getMinute() + time.getSecond() / 60.0) * 6 - 90);

                g2.setColor(theme.primaryForeground());
                g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx, cy, cx + (int) (r * 0.52 * Math.cos(hourAngle)), cy + (int) (r * 0.52 * Math.sin(hourAngle)));

                g2.setColor(theme.accentColor());
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx, cy, cx + (int) (r * 0.74 * Math.cos(minAngle)), cy + (int) (r * 0.74 * Math.sin(minAngle)));

                if (secondsVisible) {
                    double secAngle = Math.toRadians(time.getSecond() * 6 - 90);
                    g2.setColor(theme.sundayForeground());
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawLine(cx, cy, cx + (int) (r * 0.80 * Math.cos(secAngle)), cy + (int) (r * 0.80 * Math.sin(secAngle)));
                }

                g2.setColor(theme.accentColor());
                g2.fillOval(cx - 3, cy - 3, 6, 6);
            } finally {
                g2.dispose();
            }
        }
    }
}
